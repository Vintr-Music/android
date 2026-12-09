package pw.vintr.music.core.audio.equalizer.data.controller

import pw.vintr.music.core.audio.equalizer.domain.controller.EqualizerController
import pw.vintr.music.core.audio.equalizer.domain.model.BandModel
import pw.vintr.music.core.audio.equalizer.domain.model.EqualizerModel
import pw.vintr.music.core.audio.equalizer.domain.model.PresetModel
import pw.vintr.music.core.audio.player.data.engine.IosAudioEngineSession

class IosEqualizerController(
    private val audioEngineSession: IosAudioEngineSession,
) : EqualizerController {

    override suspend fun ensureReady() {
        audioEngineSession.ensureReady()
    }

    override fun applySettings(equalizerModel: EqualizerModel) {
        val eqUnit = audioEngineSession.eqUnit
        val bandCount = eqUnit.bands.size.toInt()
        equalizerModel.bands.forEach { band ->
            val index = band.number.toInt()
            if (index in 0 until bandCount) {
                val filter = eqUnit.bands[index]
                filter.bypass = !equalizerModel.enabled
                filter.gain = band.currentLevel.millibelsToGainDb()
            }
        }
        if (!equalizerModel.enabled) {
            for (index in 0 until bandCount) {
                eqUnit.bands[index].gain = 0f
            }
        }
    }

    override suspend fun readSystemEqualizer(): EqualizerModel? {
        audioEngineSession.ensureReady()
        val eqUnit = audioEngineSession.eqUnit
        val bandCount = eqUnit.bands.size.toInt()
        val bands = (0 until bandCount).map { index ->
            val filter = eqUnit.bands[index]
            BandModel(
                number = index.toShort(),
                centerFrequency = filter.frequency.toInt(),
                lowerLevel = IosAudioEngineSession.MIN_LEVEL_MILLIBELS,
                upperLevel = IosAudioEngineSession.MAX_LEVEL_MILLIBELS,
                currentLevel = filter.gain.gainDbToMillibels(),
            )
        }
        return EqualizerModel(
            bands = bands,
            presets = defaultPresets(),
            currentPreset = null,
            enabled = bands.any { it.currentLevel != 0 },
        )
    }

    private fun defaultPresets(): List<PresetModel> = listOf(
        PresetModel(number = 0, name = "Flat"),
        PresetModel(number = 1, name = "Custom"),
    )

    private fun Int.millibelsToGainDb(): Float = this / 100f

    private fun Float.gainDbToMillibels(): Int = (this * 100f).toInt()
}
