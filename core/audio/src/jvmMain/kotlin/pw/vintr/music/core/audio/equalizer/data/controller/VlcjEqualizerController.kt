package pw.vintr.music.core.audio.equalizer.data.controller

import pw.vintr.music.core.audio.equalizer.domain.controller.EqualizerController
import pw.vintr.music.core.audio.equalizer.domain.model.BandModel
import pw.vintr.music.core.audio.equalizer.domain.model.EqualizerModel
import pw.vintr.music.core.audio.equalizer.domain.model.PresetModel
import pw.vintr.music.core.audio.player.data.engine.VlcjPlaybackCore
import uk.co.caprica.vlcj.player.base.Equalizer

class VlcjEqualizerController(
    private val playbackCore: VlcjPlaybackCore,
) : EqualizerController {

    private var equalizer: Equalizer? = null
    private var bandFrequenciesHz: List<Int> = emptyList()
    private var enabled: Boolean = false

    override suspend fun ensureReady() {
        attach()
    }

    override fun applySettings(equalizerModel: EqualizerModel) {
        val instance = equalizer ?: return
        enabled = equalizerModel.enabled
        val bandCount = bandFrequenciesHz.size
        equalizerModel.bands.forEach { band ->
            val index = band.number.toInt()
            if (index in 0 until bandCount) {
                instance.setAmp(index, band.currentLevel.millibelsToAmp())
            }
        }
        playbackCore.withPlayer { player ->
            if (equalizerModel.enabled) {
                player.audio().setEqualizer(instance)
            } else {
                player.audio().setEqualizer(null)
            }
        }
    }

    override suspend fun readSystemEqualizer(): EqualizerModel? {
        attach()
        val instance = equalizer ?: return null
        val amps = instance.amps()
        val bands = bandFrequenciesHz.mapIndexed { index, frequencyHz ->
            BandModel(
                number = index.toShort(),
                centerFrequency = frequencyHz,
                lowerLevel = MIN_LEVEL_MILLIBELS,
                upperLevel = MAX_LEVEL_MILLIBELS,
                currentLevel = amps.getOrElse(index) { 0f }.ampToMillibels(),
            )
        }
        return EqualizerModel(
            bands = bands,
            presets = defaultPresets(),
            currentPreset = null,
            enabled = enabled,
        )
    }

    private fun attach() {
        if (!playbackCore.initialize()) return
        if (equalizer != null) return
        playbackCore.withFactory { factory ->
            equalizer = factory.equalizer().newEqualizer()
            bandFrequenciesHz = factory.equalizer().bands().map { it.toInt() }
        }
    }

    private fun defaultPresets(): List<PresetModel> = listOf(
        PresetModel(number = 0, name = "Flat"),
        PresetModel(number = 1, name = "Custom"),
    )

    private fun Int.millibelsToAmp(): Float = (this / 100f).coerceIn(-20f, 20f)

    private fun Float.ampToMillibels(): Int = (this * 100f).toInt()

    companion object {
        private const val MIN_LEVEL_MILLIBELS = -1_500
        private const val MAX_LEVEL_MILLIBELS = 1_500
    }
}
