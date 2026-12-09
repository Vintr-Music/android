package pw.vintr.music.core.audio.equalizer.domain.controller

import pw.vintr.music.core.audio.equalizer.domain.model.EqualizerModel

interface EqualizerController {

    suspend fun ensureReady()

    fun applySettings(equalizerModel: EqualizerModel)

    suspend fun readSystemEqualizer(): EqualizerModel?
}