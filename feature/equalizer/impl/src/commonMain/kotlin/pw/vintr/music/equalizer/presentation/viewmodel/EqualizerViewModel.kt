package pw.vintr.music.equalizer.presentation.viewmodel

import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import pw.vintr.music.core.audio.equalizer.domain.interactor.EqualizerInteractor
import pw.vintr.music.core.audio.equalizer.domain.model.BandModel
import pw.vintr.music.core.audio.equalizer.domain.model.EqualizerModel
import pw.vintr.music.core.presentation.base.BaseScreenState
import pw.vintr.music.core.presentation.base.BaseViewModel
import pw.vintr.music.core.presentation.extension.updateLoaded
import pw.vintr.music.core.presentation.extension.withLoaded
import pw.vintr.music.core.tools.extension.cancelIfActive
import pw.vintr.music.core.tools.extension.updateItem

internal class EqualizerViewModel(
    private val equalizerInteractor: EqualizerInteractor,
) : BaseViewModel() {

    private val _screenState = MutableStateFlow<BaseScreenState<EqualizerModel>>(
        value = BaseScreenState.Loading()
    )

    val screenState = _screenState.asStateFlow()

    private var saveEqualizerJob: Job? = null

    init {
        initializeEqualizer()
    }

    fun initializeEqualizer() {
        _screenState.loadWithStateHandling {
            requireNotNull(equalizerInteractor.getEqualizer())
        }
    }

    fun changeUseEqualizer(useEqualizer: Boolean) {
        _screenState.updateLoaded { equalizer ->
            equalizer.copy(enabled = useEqualizer)
        }
        applyChanges()
    }

    fun changeBandLevel(band: BandModel, level: Float) {
        _screenState.updateLoaded { equalizer ->
            equalizer.copy(
                bands = equalizer.bands
                    .toMutableList()
                    .updateItem(
                        index = equalizer.bands.indexOf(band)
                    ) { item -> item.copy(currentLevel = level.toInt()) },
                enabled = true
            )
        }
    }

    fun applyChanges() {
        saveEqualizerJob.cancelIfActive()
        saveEqualizerJob = launch {
            _screenState.withLoaded { equalizer ->
                equalizerInteractor.applyEqualizer(equalizer)
            }
        }
    }
}
