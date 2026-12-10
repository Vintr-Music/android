package pw.vintr.music.playlist.addtrack.presentation.viewmodel

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.launch
import pw.vintr.music.core.domain.alert.interactor.AlertInteractor
import pw.vintr.music.core.domain.alert.model.CommonError
import pw.vintr.music.core.navigation.navigator.NavigatorType
import pw.vintr.music.core.presentation.base.BaseScreenState
import pw.vintr.music.core.presentation.base.BaseViewModel
import pw.vintr.music.core.presentation.base.mapToScreenState
import pw.vintr.music.core.presentation.extension.updateLoaded
import pw.vintr.music.core.tools.extension.addItem
import pw.vintr.music.core.tools.extension.removeItem
import pw.vintr.music.playlist.common.domain.interactor.PlaylistInteractor
import pw.vintr.music.playlist.common.domain.model.PlaylistModel
import pw.vintr.music.playlist.create.presentation.navigation.PlaylistCreateNavigationScreen

internal class PlaylistAddTrackViewModel(
    private val trackId: String,
    private val playlistInteractor: PlaylistInteractor,
    private val alertInteractor: AlertInteractor,
) : BaseViewModel() {

    @OptIn(ExperimentalCoroutinesApi::class)
    private val _playlistsState = playlistInteractor.dataFlow
        .mapLatest(::mapToScreenState)

    private val _playlistsWithTrackState =
        MutableStateFlow<BaseScreenState<List<PlaylistModel>>>(BaseScreenState.Loading())

    private val _playlistsWithLoadingState =
        MutableStateFlow<List<PlaylistModel>>(listOf())

    val screenState = combine(
        _playlistsState,
        _playlistsWithTrackState,
        _playlistsWithLoadingState,
    ) { playlists, withTrack, withInteraction ->
        when {
            playlists is BaseScreenState.Error || withTrack is BaseScreenState.Error -> {
                BaseScreenState.Error()
            }
            playlists is BaseScreenState.Empty -> {
                BaseScreenState.Empty()
            }
            playlists is BaseScreenState.Loaded && withTrack is BaseScreenState.Loaded -> {
                BaseScreenState.Loaded(
                    data = playlists.data.map { playlist ->
                        PlaylistInteractionItem(
                            playlist = playlist,
                            containsTargetTrack = withTrack.data.contains(playlist),
                            isLoading = withInteraction.contains(playlist),
                        )
                    },
                    isRefreshing = playlists.isRefreshing || withTrack.isRefreshing,
                )
            }
            else -> {
                BaseScreenState.Loading()
            }
        }
    }.stateInThis(BaseScreenState.Loading())

    init {
        loadData()
    }

    fun loadData() {
        launch { playlistInteractor.loadPlaylists() }

        _playlistsWithTrackState.loadWithStateHandling {
            playlistInteractor.getPlaylistsWithTrack(trackId)
        }
    }

    fun addTrackToPlaylist(playlist: PlaylistModel) {
        if (_playlistsWithLoadingState.value.contains(playlist)) {
            return
        }

        launch(createExceptionHandler {
            alertInteractor.showAlert(CommonError())
        }) {
            withLoading(
                setLoadingCallback = { isLoading ->
                    if (isLoading) {
                        _playlistsWithLoadingState.addItem(playlist)
                    } else {
                        _playlistsWithLoadingState.removeItem(playlist)
                    }
                },
                action = {
                    playlistInteractor.addTrackToPlaylist(
                        playlistId = playlist.id,
                        trackId = trackId,
                    )
                    _playlistsWithTrackState.updateLoaded { items ->
                        items
                            .toMutableList()
                            .apply { add(playlist) }
                    }
                },
            )
        }
    }

    fun openCreatePlaylist() {
        navigator.forward(
            screen = PlaylistCreateNavigationScreen,
            type = NavigatorType.Root,
        )
    }
}

internal data class PlaylistInteractionItem(
    val playlist: PlaylistModel,
    val containsTargetTrack: Boolean,
    val isLoading: Boolean,
)
