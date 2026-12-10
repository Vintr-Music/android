package pw.vintr.music.app.presentation

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import pw.vintr.music.confirmdialog.ConfirmDialogLauncher
import pw.vintr.music.core.audio.player.domain.interactor.PlayerInteractor
import pw.vintr.music.core.audio.visualizer.domain.interactor.VisualizerInteractor
import pw.vintr.music.core.domain.alert.interactor.AlertInteractor
import pw.vintr.music.core.domain.alert.model.AlertState
import pw.vintr.music.core.domain.primaryLoader.PrimaryLoaderInteractor
import pw.vintr.music.core.domain.user.useCase.GetAuthorizeStateUseCase
import pw.vintr.music.core.presentation.base.BaseViewModel
import pw.vintr.music.server.common.domain.usecase.selection.GetIsServerSelectedUseCase

class AppViewModel(
    private val getAuthorizeStateUseCase: GetAuthorizeStateUseCase,
    private val getSelectedServerIdUseCase: GetIsServerSelectedUseCase,
    private val visualizerInteractor: VisualizerInteractor,
    private val playerInteractor: PlayerInteractor,
    private val alertInteractor: AlertInteractor,
    primaryLoaderInteractor: PrimaryLoaderInteractor,
    private val confirmDialogLauncher: ConfirmDialogLauncher,
) : BaseViewModel() {

    val initialState = MutableStateFlow(value = getInitialState()).asStateFlow()

    val primaryLoaderState = primaryLoaderInteractor.primaryLoaderState
        .stateInThis(initialValue = false)

    val alertState = alertInteractor.alertState
        .stateInThis(initialValue = AlertState())

    init {
        collectAskPlaySpeakersEvent()
    }

    private fun getInitialState(): AppInitialState {
        val isAuthorized = getAuthorizeStateUseCase.invoke()
        val serverSelected = getSelectedServerIdUseCase.invoke()

        return when {
            isAuthorized && serverSelected -> {
                AppInitialState.Authorized
            }
            isAuthorized -> {
                AppInitialState.ServerSelection
            }
            else -> {
                AppInitialState.Login
            }
        }
    }

    fun setAudioPermissionGranted(isGranted: Boolean) {
        visualizerInteractor.setPermissionGranted(isGranted)
    }

    fun hideAlert() {
        alertInteractor.hideAlert()
    }

    private fun collectAskPlaySpeakersEvent() {
        launch(Dispatchers.Main) {
            playerInteractor.askPlaySpeakersEvent.collectLatest {
                confirmDialogLauncher.openSpeakerPlayConfirmDialog {
                    launch(Dispatchers.Main) { it.invoke() }
                }
            }
        }
    }
}

sealed interface AppInitialState {

    data object Login : AppInitialState

    data object ServerSelection : AppInitialState

    data object Authorized : AppInitialState
}
