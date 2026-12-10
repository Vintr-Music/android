package pw.vintr.music.core.audio.equalizer.data.controller

import android.media.audiofx.Equalizer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.launch
import pw.vintr.music.core.audio.equalizer.data.mapper.toModel
import pw.vintr.music.core.audio.equalizer.domain.controller.EqualizerController
import pw.vintr.music.core.audio.equalizer.domain.model.EqualizerModel
import pw.vintr.music.core.audio.player.data.session.AudioSessionRepository

class AndroidEqualizerController(
    private val audioSessionRepository: AudioSessionRepository,
) : EqualizerController {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var equalizer: Equalizer? = null
    private var pendingSettings: EqualizerModel? = null
    private var lastSessionId = audioSessionRepository.getSessionId()

    init {
        scope.launch {
            audioSessionRepository.getSessionIdFlow()
                .filter { it != lastSessionId }
                .collectLatest { sessionId ->
                    attach(sessionId)
                }
        }
    }

    private fun attach(sessionId: Int) {
        // sessionId 0 is the global output mix (system-wide); never attach to it.
        if (sessionId <= 0) {
            equalizer?.release()
            equalizer = null
            lastSessionId = sessionId
            return
        }
        if (sessionId == lastSessionId && equalizer != null) {
            pendingSettings?.let(::applyToEffect)
            return
        }

        equalizer?.release()
        equalizer = Equalizer(0, sessionId)
        lastSessionId = sessionId
        pendingSettings?.let(::applyToEffect)
    }

    override suspend fun ensureReady() {
        attach(audioSessionRepository.getSessionId())
    }

    override fun applySettings(equalizerModel: EqualizerModel) {
        pendingSettings = equalizerModel
        applyToEffect(equalizerModel)
    }

    private fun applyToEffect(equalizerModel: EqualizerModel) {
        equalizer?.let { effect ->
            effect.setEnabled(equalizerModel.enabled)
            equalizerModel.bands.forEach { band ->
                effect.setBandLevel(band.number, band.currentLevel.toShort())
            }
        }
    }

    override suspend fun readSystemEqualizer(): EqualizerModel? {
        attach(audioSessionRepository.getSessionId())
        return equalizer?.toModel()
    }
}
