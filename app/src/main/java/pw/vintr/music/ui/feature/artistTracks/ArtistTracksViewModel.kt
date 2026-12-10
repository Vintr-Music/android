package pw.vintr.music.ui.feature.artistTracks
import pw.vintr.music.trackactionsheet.presentation.navigation.TrackActionNavigationScreen

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import pw.vintr.music.app.constants.ConfigConstants.TRACKS_PAGE_SIZE
import pw.vintr.music.core.domain.library.model.artist.ArtistModel
import pw.vintr.music.core.domain.library.model.track.TrackModel
import pw.vintr.music.core.domain.library.useCase.GetShuffledTracksPageUseCase
import pw.vintr.music.core.domain.pagination.controller.PaginationController
import pw.vintr.music.core.domain.pagination.model.PageInteractionState
import pw.vintr.music.core.domain.pagination.model.withFirstPageLoading
import pw.vintr.music.core.domain.pagination.model.withNextPageLoading
import pw.vintr.music.core.audio.player.domain.interactor.PlayerInteractor
import pw.vintr.music.core.audio.player.domain.model.session.PlayerSessionModel
import pw.vintr.music.core.audio.player.domain.model.state.PlayerStatusModel
import pw.vintr.music.core.presentation.extension.withLoaded
import pw.vintr.music.core.presentation.base.BaseScreenState
import pw.vintr.music.core.presentation.base.BaseViewModel
import pw.vintr.music.trackactionsheet.domain.model.TrackAction
import pw.vintr.music.core.navigation.navigator.NavigatorType
import pw.vintr.music.ui.navigation.Screen

class ArtistTracksViewModel(
    private val artist: ArtistModel,
    private val playingSessionId: String,
    private val getShuffledTracksPageUseCase: GetShuffledTracksPageUseCase,
    private val playerInteractor: PlayerInteractor,
) : BaseViewModel() {

    private val tracksPagingController = PaginationController(
        limit = TRACKS_PAGE_SIZE
    ) { limit, offset ->
        getShuffledTracksPageUseCase(
            artist = artist.name,
            sessionId = playingSessionId,
            offset = offset,
            limit = limit
        )
    }

    private val _pageInteractionState = MutableStateFlow<PageInteractionState>(
        value = PageInteractionState.Loading
    )

    val screenState = combine(
        _pageInteractionState,
        playerInteractor.playerState,
        tracksPagingController.pagingState,
    ) { pageInteractionState, playerState, pagingState ->
        when (pageInteractionState) {
            is PageInteractionState.Loading -> {
                BaseScreenState.Loading()
            }
            is PageInteractionState.Error -> {
                BaseScreenState.Error()
            }
            is PageInteractionState.Succeed -> {
                BaseScreenState.Loaded(
                    data = ArtistTracksScreenData(
                        artist = artist,
                        tracks = pagingState.items,
                        totalCount = pagingState.totalCount,
                        playingState = if (
                            playerState.session.let { session ->
                                session is PlayerSessionModel.Artist &&
                                    session.artist.name == artist.name
                            }
                        ) {
                            ArtistTracksScreenData.PlayingState(
                                playingTrack = playerState.currentTrack,
                                playerStatus = playerState.status
                            )
                        } else {
                            ArtistTracksScreenData.PlayingState(
                                playingTrack = playerState.currentTrack
                            )
                        },
                        hasNextPage = pagingState.hasNext,
                        hasFailedPage = pageInteractionState.hasFailedPage,
                        loadingNextPage = pageInteractionState.loadingNextPage,
                    )
                )
            }
        }
    }.stateInThis(BaseScreenState.Loading())

    init {
        loadInitialData()
    }

    fun loadInitialData() {
        launch(createExceptionHandler()) {
            _pageInteractionState.withFirstPageLoading {
                tracksPagingController.loadFirstPage()
            }
        }
    }

    fun loadNextPage() {
        launch(createExceptionHandler()) {
            _pageInteractionState.withNextPageLoading {
                tracksPagingController.loadNextPage()
            }
        }
    }

    fun playArtist(startIndex: Int = 0) {
        launch {
            screenState.withLoaded {
                playerInteractor.playArtist(
                    artist = artist,
                    startIndex = startIndex,
                    tracks = it.tracks,
                    totalCount = it.totalCount,
                    sessionId = playingSessionId,
                )
            }
        }
    }

    fun pauseArtist() {
        playerInteractor.pause()
    }

    fun resumeArtist() {
        playerInteractor.resume()
    }

    fun openTrackAction(track: TrackModel) {
        navigator.forward(
            TrackActionNavigationScreen(
                trackModel = track,
                allowedActions = TrackAction.actionsExceptAlbumNavigate
            ),
            NavigatorType.Root
        )
    }
}

data class ArtistTracksScreenData(
    val artist: ArtistModel,
    val tracks: List<TrackModel>,
    val totalCount: Int,
    val playingState: PlayingState,
    val hasNextPage: Boolean,
    val hasFailedPage: Boolean,
    val loadingNextPage: Boolean,
) {
    val title = artist.name

    data class PlayingState(
        val playingTrack: TrackModel? = null,
        val playerStatus: PlayerStatusModel = PlayerStatusModel.IDLE
    )
}