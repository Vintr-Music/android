package pw.vintr.music.root.presentation.viewmodel

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import pw.vintr.music.core.audio.player.domain.interactor.PlayerInteractor
import pw.vintr.music.core.audio.player.domain.model.state.PlayerStateHolderModel
import pw.vintr.music.core.audio.player.domain.model.state.PlayerStatusModel
import pw.vintr.music.core.navigation.navigator.NavigatorType
import pw.vintr.music.core.presentation.base.BaseViewModel
import pw.vintr.music.root.presentation.navigation.TabNavigator
import pw.vintr.music.root.presentation.navigation.tabs

internal class RootViewModel(
    private val playerInteractor: PlayerInteractor,
) : BaseViewModel() {

    init {
        setNavigatorType(TabNavigator.Home)
    }

    val bottomTabs = MutableStateFlow(tabs).asStateFlow()

    val playerStateFlow = playerInteractor.playerState
        .stateInThis(PlayerStateHolderModel())

    fun setNavigatorType(navigatorType: NavigatorType) {
        navigator.switchNavigatorType(navigatorType)
    }

    fun backToTabStart(navigatorType: NavigatorType) {
        navigator.backToStart(navigatorType)
    }

    fun restoreNavigatorType(route: String) {
        tabs
            .find { it.route == route }
            ?.let { setNavigatorType(it.navigatorType) }
    }

    fun onNowPlayingControlClick(state: PlayerStateHolderModel) {
        when (state.status) {
            PlayerStatusModel.IDLE,
            PlayerStatusModel.PAUSED,
            PlayerStatusModel.LOADING -> {
                playerInteractor.resume()
            }
            PlayerStatusModel.PLAYING -> {
                playerInteractor.pause()
            }
        }
    }

    fun seekToTrack(index: Int) {
        if (playerStateFlow.value.currentTrackIndex != index) {
            playerInteractor.seekToTrack(index, autoPlay = false)
        }
    }
}
