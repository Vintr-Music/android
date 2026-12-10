package pw.vintr.music.playlist.list.presentation.viewmodel

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.launch
import pw.vintr.music.core.navigation.navigator.NavigatorType
import pw.vintr.music.core.presentation.base.BaseScreenState
import pw.vintr.music.core.presentation.base.BaseViewModel
import pw.vintr.music.core.presentation.base.mapToScreenState
import pw.vintr.music.playlist.common.domain.interactor.PlaylistInteractor
import pw.vintr.music.playlist.common.domain.model.PlaylistModel
import pw.vintr.music.playlist.create.presentation.navigation.PlaylistCreateNavigationScreen
import pw.vintr.music.playlist.details.presentation.navigation.PlaylistDetailsNavigationScreen

internal class PlaylistListViewModel(
    private val playlistInteractor: PlaylistInteractor,
) : BaseViewModel() {

    @OptIn(ExperimentalCoroutinesApi::class)
    val screenState = playlistInteractor.dataFlow
        .mapLatest(::mapToScreenState)
        .stateInThis(BaseScreenState.Loading())

    init {
        loadData()
    }

    fun loadData() {
        launch { playlistInteractor.loadPlaylists() }
    }

    fun refreshData() {
        launch { playlistInteractor.refreshPlaylists() }
    }

    fun openCreatePlaylist() {
        navigator.forward(
            screen = PlaylistCreateNavigationScreen,
            type = NavigatorType.Root,
        )
    }

    fun openPlaylist(playlist: PlaylistModel) {
        navigator.forward(PlaylistDetailsNavigationScreen(playlist.id))
    }
}
