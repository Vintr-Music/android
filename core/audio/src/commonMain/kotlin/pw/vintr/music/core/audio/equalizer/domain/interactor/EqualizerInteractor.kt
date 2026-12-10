package pw.vintr.music.core.audio.equalizer.domain.interactor

import kotlinx.coroutines.launch
import pw.vintr.music.core.audio.equalizer.data.mapper.toCacheObject
import pw.vintr.music.core.audio.equalizer.data.mapper.toModel
import pw.vintr.music.core.audio.equalizer.domain.controller.EqualizerController
import pw.vintr.music.core.audio.equalizer.domain.model.EqualizerModel
import pw.vintr.music.core.audio.equalizer.domain.repository.EqualizerRepository
import pw.vintr.music.core.domain.base.BaseInteractor

class EqualizerInteractor(
    private val equalizerController: EqualizerController,
    private val equalizerRepository: EqualizerRepository,
) : BaseInteractor() {

    private var equalizerModel: EqualizerModel? = null

    fun initAsync() {
        launch { restoreAndApply() }
    }

    suspend fun getEqualizer(): EqualizerModel? {
        if (equalizerModel == null) {
            restoreAndApply()
        }
        return equalizerModel
    }

    suspend fun applyEqualizer(equalizerModel: EqualizerModel) {
        equalizerController.ensureReady()
        equalizerController.applySettings(equalizerModel)
        equalizerRepository.saveEqualizer(equalizerModel.toCacheObject())
        this.equalizerModel = equalizerModel
    }

    private suspend fun restoreAndApply() {
        equalizerController.ensureReady()
        val cachedEqualizer = equalizerRepository.getEqualizer()?.toModel()
        equalizerModel = cachedEqualizer ?: equalizerController.readSystemEqualizer()
        cachedEqualizer?.let { equalizerController.applySettings(it) }
    }
}
