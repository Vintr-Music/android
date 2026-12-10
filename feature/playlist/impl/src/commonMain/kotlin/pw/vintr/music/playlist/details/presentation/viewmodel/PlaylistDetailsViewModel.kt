package pw.vintr.music.playlist.details.presentation.viewmodel

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString
import pw.vintr.music.core.audio.player.domain.interactor.PlayerInteractor
import pw.vintr.music.core.audio.player.domain.model.session.PlayerSessionModel
import pw.vintr.music.core.audio.player.domain.model.state.PlayerStatusModel
import pw.vintr.music.core.domain.library.model.track.TrackModel
import pw.vintr.music.core.navigation.dialog.ConfirmDialogData
import pw.vintr.music.core.navigation.dialog.ConfirmDialogNavigationScreen
import pw.vintr.music.core.navigation.dialog.ConfirmResult
import pw.vintr.music.core.navigation.navigator.NavigatorType
import pw.vintr.music.core.presentation.base.BaseScreenState
import pw.vintr.music.core.presentation.base.BaseViewModel
import pw.vintr.music.core.presentation.extension.updateLoaded
import pw.vintr.music.core.presentation.extension.updateWithLoaded
import pw.vintr.music.core.presentation.extension.withLoaded
import pw.vintr.music.feature.playlist.impl.resources.Res
import pw.vintr.music.feature.playlist.impl.resources.common_cancel
import pw.vintr.music.feature.playlist.impl.resources.common_confirmation
import pw.vintr.music.feature.playlist.impl.resources.common_delete
import pw.vintr.music.feature.playlist.impl.resources.playlist_delete_text
import pw.vintr.music.feature.playlist.impl.resources.playlist_delete_track_text
import pw.vintr.music.playlist.actionsheet.domain.model.PlaylistAction
import pw.vintr.music.playlist.actionsheet.presentation.entity.PlaylistActionResult
import pw.vintr.music.playlist.actionsheet.presentation.entity.PlaylistActionSheetInfo
import pw.vintr.music.playlist.actionsheet.presentation.navigation.PlaylistActionNavigationScreen
import pw.vintr.music.playlist.common.domain.interactor.PlaylistInteractor
import pw.vintr.music.playlist.common.domain.model.PlaylistModel
import pw.vintr.music.playlist.common.domain.model.PlaylistRecordModel
import pw.vintr.music.playlist.edit.presentation.navigation.PlaylistEditNavigationScreen
import pw.vintr.music.trackactionsheet.domain.model.TrackAction
import pw.vintr.music.trackactionsheet.presentation.entity.TrackActionResult
import pw.vintr.music.trackactionsheet.presentation.navigation.TrackActionNavigationScreen

internal class PlaylistDetailsViewModel(
    private val playlistId: String,
    private val playerInteractor: PlayerInteractor,
    private val playlistInteractor: PlaylistInteractor,
) : BaseViewModel() {

    private val _screenState = MutableStateFlow<BaseScreenState<PlaylistDetailsScreenData>>(
        value = BaseScreenState.Loading(),
    )

    val playlistPlayingState = playerInteractor.playerState.map {
        val session = it.session
        if (session is PlayerSessionModel.Playlist && session.playlistId == playlistId) {
            PlaylistPlayingState(
                playingTrack = it.currentTrack,
                playerStatus = it.status,
            )
        } else {
            PlaylistPlayingState(it.currentTrack)
        }
    }.stateInThis(PlaylistPlayingState())

    val screenState = _screenState.asStateFlow()

    init {
        loadData()
        subscribePlaylistEvents()
    }

    fun loadData() {
        _screenState.loadWithStateHandling(
            emptyCheckAction = { it.records.isEmpty() },
        ) {
            val tracks = async {
                playlistInteractor.getPlaylistTracks(playlistId)
            }
            val playlist = async {
                playlistInteractor.getPlaylistById(playlistId)
            }

            PlaylistDetailsScreenData(
                playlist = playlist.await(),
                records = tracks.await(),
            )
        }
    }

    private fun subscribePlaylistEvents() {
        launch {
            playlistInteractor.events
                .filter { it.playlistId == playlistId }
                .collectLatest(::processPlaylistEvent)
        }
    }

    private fun processPlaylistEvent(event: PlaylistInteractor.Event) {
        when (event) {
            is PlaylistInteractor.Event.UpdatedPlaylistInfo -> {
                onPlaylistInfoUpdated(event.playlist)
            }
            is PlaylistInteractor.Event.AddedTrack -> {
                onTrackAdded(event.record)
            }
            is PlaylistInteractor.Event.RemovedTrack -> {
                onTrackRemoved(event.record)
            }
            is PlaylistInteractor.Event.UpdatedTracks -> {
                onTracksUpdated(event.records)
            }
        }
    }

    private fun onPlaylistInfoUpdated(updatedPlaylist: PlaylistModel) {
        _screenState.updateLoaded { freezeData ->
            freezeData.copy(playlist = updatedPlaylist)
        }
    }

    private fun onTrackAdded(record: PlaylistRecordModel) {
        _screenState.updateLoaded(onDifferentType = { loadData() }) { freezeData ->
            freezeData.copy(records = listOf(record, *freezeData.records.toTypedArray()))
        }
    }

    private fun onTrackRemoved(record: PlaylistRecordModel) {
        _screenState.updateWithLoaded(onDifferentType = { loadData() }) { freezeData ->
            val newRecords = freezeData.records
                .filter { it != record }

            if (newRecords.isNotEmpty()) {
                BaseScreenState.Loaded(freezeData.copy(records = newRecords))
            } else {
                BaseScreenState.Empty()
            }
        }
    }

    private fun onTracksUpdated(records: List<PlaylistRecordModel>) {
        _screenState.updateLoaded(onDifferentType = { loadData() }) { freezeData ->
            freezeData.copy(records = records)
        }
    }

    fun playPlaylist(startIndex: Int = 0) {
        launch {
            _screenState.withLoaded { data ->
                playerInteractor.playPlaylist(
                    tracks = data.records.map { it.track },
                    playlistId = data.playlist.id,
                    startIndex = startIndex,
                )
            }
        }
    }

    fun pausePlaylist() {
        playerInteractor.pause()
    }

    fun resumePlaylist() {
        playerInteractor.resume()
    }

    fun openTrackAction(record: PlaylistRecordModel) {
        handleResult(TrackActionResult.KEY) {
            navigator.forwardWithResult<TrackActionResult>(
                screen = TrackActionNavigationScreen(
                    trackModel = record.track,
                    allowedActions = listOf(
                        TrackAction.GO_TO_ALBUM,
                        TrackAction.GO_TO_ARTIST,
                        TrackAction.PLAY_NEXT,
                        TrackAction.ADD_TO_QUEUE,
                        TrackAction.DELETE_FROM_PLAYLIST,
                    ),
                ),
                type = NavigatorType.Root,
                resultKey = TrackActionResult.KEY,
            ) { result ->
                if (result.action == TrackAction.DELETE_FROM_PLAYLIST) {
                    openDeleteTrackConfirm { deleteTrackFromPlaylist(record) }
                }
            }
        }
    }

    private fun deleteTrackFromPlaylist(record: PlaylistRecordModel) {
        launch(createExceptionHandler()) {
            withPrimaryLoader { playlistInteractor.removeTrackFromPlaylist(record) }
        }
    }

    fun openPlaylistAction() {
        _screenState.withLoaded { screenData ->
            val screen = PlaylistActionNavigationScreen(
                playlistActionSheetInfo = PlaylistActionSheetInfo(
                    playlist = screenData.playlist,
                    tracksCount = screenData.records.size,
                    playDurationMillis = screenData.records
                        .sumOf { it.track.format.duration }
                        .toLong(),
                ),
            )

            handleResult(PlaylistActionResult.KEY) {
                navigator.forwardWithResult<PlaylistActionResult>(
                    screen,
                    NavigatorType.Root,
                    PlaylistActionResult.KEY,
                ) {
                    handlePlaylistAction(
                        action = it.action,
                        tracks = screenData.records.map { record -> record.track },
                    )
                }
            }
        }
    }

    private fun handlePlaylistAction(
        action: PlaylistAction,
        tracks: List<TrackModel>,
    ) {
        when (action) {
            PlaylistAction.PLAY_NEXT -> {
                launch { playerInteractor.setPlayNext(tracks) }
            }
            PlaylistAction.ADD_TO_QUEUE -> {
                launch { playerInteractor.addToQueue(tracks) }
            }
            PlaylistAction.EDIT_PLAYLIST -> {
                navigator.forward(
                    screen = PlaylistEditNavigationScreen(playlistId),
                    type = NavigatorType.Root,
                )
            }
            PlaylistAction.DELETE_PLAYLIST -> {
                openDeletePlaylistConfirm { deletePlaylist() }
            }
        }
    }

    private fun openDeleteTrackConfirm(onDelete: () -> Unit) {
        launch {
            navigator.forwardWithResult<ConfirmResult>(
                screen = ConfirmDialogNavigationScreen(
                    data = ConfirmDialogData.Text(
                        title = getString(Res.string.common_confirmation),
                        message = getString(Res.string.playlist_delete_track_text),
                        acceptText = getString(Res.string.common_delete),
                        declineText = getString(Res.string.common_cancel),
                    ),
                ),
                type = NavigatorType.Root,
                resultKey = ConfirmResult.KEY,
            ) {
                if (it == ConfirmResult.ACCEPT) {
                    onDelete()
                }
            }
        }
    }

    private fun openDeletePlaylistConfirm(onDelete: () -> Unit) {
        launch {
            navigator.forwardWithResult<ConfirmResult>(
                screen = ConfirmDialogNavigationScreen(
                    data = ConfirmDialogData.Text(
                        title = getString(Res.string.common_confirmation),
                        message = getString(Res.string.playlist_delete_text),
                        acceptText = getString(Res.string.common_delete),
                        declineText = getString(Res.string.common_cancel),
                    ),
                ),
                type = NavigatorType.Root,
                resultKey = ConfirmResult.KEY,
            ) {
                if (it == ConfirmResult.ACCEPT) {
                    onDelete()
                }
            }
        }
    }

    private fun deletePlaylist() {
        launch(context = Dispatchers.Main + createExceptionHandler()) {
            withPrimaryLoader { playlistInteractor.removePlaylist(playlistId) }
            navigator.back()
        }
    }
}

internal data class PlaylistDetailsScreenData(
    val playlist: PlaylistModel,
    val records: List<PlaylistRecordModel>,
) {
    val title = playlist.name

    val subtitle = playlist.description
}

internal data class PlaylistPlayingState(
    val playingTrack: TrackModel? = null,
    val playerStatus: PlayerStatusModel = PlayerStatusModel.IDLE,
)
