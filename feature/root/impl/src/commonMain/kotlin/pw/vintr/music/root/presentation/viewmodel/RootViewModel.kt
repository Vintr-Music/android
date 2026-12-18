package pw.vintr.music.root.presentation.viewmodel

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import pw.vintr.music.core.audio.player.domain.interactor.PlayerInteractor
import pw.vintr.music.core.audio.player.domain.model.config.PlayerRepeatMode
import pw.vintr.music.core.audio.player.domain.model.config.PlayerShuffleMode
import pw.vintr.music.core.audio.player.domain.model.state.PlayerProgressModel
import pw.vintr.music.core.audio.player.domain.model.state.PlayerStateHolderModel
import pw.vintr.music.core.audio.player.domain.model.state.PlayerStatusModel
import pw.vintr.music.core.domain.library.model.track.TrackModel
import pw.vintr.music.core.navigation.navigator.NavigatorType
import pw.vintr.music.core.presentation.base.BaseViewModel
import pw.vintr.music.albumdetails.presentation.navigation.AlbumDetailsNavigationScreen
import pw.vintr.music.equalizer.presentation.navigation.EqualizerNavigationScreen
import pw.vintr.music.nowplaying.managesession.presentation.navigation.ManageSessionNavigationScreen
import pw.vintr.music.root.presentation.navigation.TabNavigator
import pw.vintr.music.root.presentation.navigation.tabs
import pw.vintr.music.trackactionsheet.domain.model.TrackAction
import pw.vintr.music.trackactionsheet.presentation.navigation.TrackActionNavigationScreen

internal class RootViewModel(
    private val playerInteractor: PlayerInteractor,
) : BaseViewModel() {

    data class SeekSnapshot(
        val value: Float = 0f,
        val isSeeking: Boolean = false,
        val seekMediaId: String? = null,
    )

    val bottomTabs = MutableStateFlow(tabs).asStateFlow()

    val playerStateFlow = playerInteractor.playerState
        .stateInThis(PlayerStateHolderModel())

    private val seekProgress = MutableStateFlow(value = SeekSnapshot())

    val playerProgressFlow = combine(
        playerInteractor.playProgressState,
        seekProgress,
    ) { playerProgress, seekSnapshot ->
        val isLoading = playerProgress.isLoading
        val seekCurrentMedia = seekSnapshot.seekMediaId == playerProgress.mediaId

        val progress = when {
            seekSnapshot.isSeeking -> seekSnapshot.value
            playerProgress.isOnStart -> playerProgress.progress
            isLoading && seekCurrentMedia -> seekSnapshot.value
            else -> playerProgress.progress
        }

        playerProgress.copy(progress = progress)
    }.stateInThis(PlayerProgressModel())

    val volumeState = MutableStateFlow(playerInteractor.getVolume())

    init {
        setNavigatorType(TabNavigator.Home)
    }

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

    fun pause() {
        playerInteractor.pause()
    }

    fun resume() {
        playerInteractor.resume()
    }

    fun backward() {
        playerInteractor.backward()
    }

    fun forward() {
        playerInteractor.forward()
    }

    fun setNextRepeatMode(currentRepeatMode: PlayerRepeatMode) {
        val nextMode = when (currentRepeatMode) {
            PlayerRepeatMode.OFF -> PlayerRepeatMode.ON_SESSION
            PlayerRepeatMode.ON_SINGLE -> PlayerRepeatMode.OFF
            PlayerRepeatMode.ON_SESSION -> PlayerRepeatMode.ON_SINGLE
        }
        playerInteractor.setRepeatMode(nextMode)
    }

    fun setNextShuffleMode(currentShuffleMode: PlayerShuffleMode) {
        val nextMode = when (currentShuffleMode) {
            PlayerShuffleMode.OFF -> PlayerShuffleMode.ON
            PlayerShuffleMode.ON -> PlayerShuffleMode.OFF
        }
        playerInteractor.setShuffleMode(nextMode)
    }

    fun onSeek(value: Float) {
        seekProgress.value = SeekSnapshot(
            value = value,
            isSeeking = true,
            seekMediaId = playerStateFlow.value.currentTrack?.md5,
        )
    }

    fun onSeekEnd() {
        playerInteractor.seekTo(seekProgress.value.value.toLong())
        launch {
            delay(timeMillis = 500)
            seekProgress.update { it.copy(isSeeking = false) }
        }
    }

    fun setVolume(volume: Float) {
        val coerced = volume.coerceIn(0f, 1f)
        volumeState.value = coerced
        playerInteractor.setVolume(coerced)
    }

    fun openTrackAction(trackModel: TrackModel) {
        navigator.forward(
            screen = TrackActionNavigationScreen(
                trackModel = trackModel,
                allowedActions = listOf(
                    TrackAction.GO_TO_ALBUM,
                    TrackAction.GO_TO_ARTIST,
                    TrackAction.ADD_TO_PLAYLIST,
                ),
            ),
            type = NavigatorType.Root,
        )
    }

    fun openManageSession() {
        navigator.forward(
            screen = ManageSessionNavigationScreen,
            type = NavigatorType.Root,
        )
    }

    fun openEqualizer() {
        navigator.forward(EqualizerNavigationScreen)
    }

    fun openCurrentAlbum() {
        playerStateFlow.value.currentTrack?.metadata?.albumModel?.let { album ->
            navigator.forward(AlbumDetailsNavigationScreen(album))
        }
    }
}
