package pw.vintr.music.home.presentation.viewmodel

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import kotlin.time.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import pw.vintr.music.albumdetails.presentation.navigation.AlbumDetailsNavigationScreen
import pw.vintr.music.core.audio.player.domain.interactor.PlayerInteractor
import pw.vintr.music.core.audio.player.domain.model.session.PlayerSessionModel
import pw.vintr.music.core.audio.player.domain.model.state.PlayerStatusModel
import pw.vintr.music.core.audio.visualizer.domain.interactor.VisualizerInteractor
import pw.vintr.music.core.audio.visualizer.domain.model.VisualizerState
import pw.vintr.music.core.domain.library.model.album.AlbumModel
import pw.vintr.music.core.domain.library.useCase.GetShuffledTracksPageUseCase
import pw.vintr.music.core.presentation.base.BaseScreenState
import pw.vintr.music.core.presentation.base.BaseViewModel
import pw.vintr.music.core.presentation.extension.updateLoaded
import pw.vintr.music.core.tools.random.generateRandomString
import pw.vintr.music.home.domain.model.MainPageWelcomeModel
import pw.vintr.music.home.domain.usecase.GetMainPageContentUseCase
import pw.vintr.music.home.presentation.mapper.toPresentationModel
import pw.vintr.music.home.presentation.model.FlowPlayingState
import pw.vintr.music.home.presentation.model.HomeScreenPresentationModel

internal class HomeViewModel(
    private val getMainPageContentUseCase: GetMainPageContentUseCase,
    private val getShuffledTracksPageUseCase: GetShuffledTracksPageUseCase,
    private val playerInteractor: PlayerInteractor,
    visualizerInteractor: VisualizerInteractor,
) : BaseViewModel() {

    companion object {
        private const val FLOW_SESSION_ID_LENGTH = 10
    }

    private val _screenState = MutableStateFlow<BaseScreenState<HomeScreenPresentationModel>>(
        value = BaseScreenState.Loading()
    )
    val screenState = _screenState.asStateFlow()

    private val _isLoadingFlow = MutableStateFlow(false)
    val flowPlayingState = combine(
        _isLoadingFlow,
        playerInteractor.playerState,
    ) { isLoading, playerState ->
        if (playerState.session is PlayerSessionModel.Flow) {
            FlowPlayingState(
                playingTrack = playerState.currentTrack,
                playerStatus = if (isLoading) {
                    PlayerStatusModel.LOADING
                } else {
                    playerState.status
                },
                currentIsFlow = playerState.currentTrack != null,
            )
        } else {
            FlowPlayingState(
                playingTrack = playerState.currentTrack,
                playerStatus = if (isLoading) {
                    PlayerStatusModel.LOADING
                } else {
                    PlayerStatusModel.IDLE
                }
            )
        }
    }.stateInThis(FlowPlayingState())

    val visualizerState = visualizerInteractor.visualizerStateFlow
        .stateInThis(initialValue = VisualizerState())

    init {
        loadData()
    }

    fun loadData() {
        _screenState.loadWithStateHandling { loadScreenData() }
    }

    fun refreshData() {
        _screenState.refreshWithStateHandling { loadScreenData() }
    }

    fun refreshWelcome() {
        _screenState.updateLoaded {
            it.copy(welcome = currentWelcomePresentationModel())
        }
    }

    fun playFlow() {
        if (flowPlayingState.value.currentIsFlow) {
            playerInteractor.resume()
        } else {
            playNewFlow()
        }
    }

    fun pauseFlow() {
        playerInteractor.pause()
    }

    fun playNewFlow() {
        launch(createExceptionHandler()) {
            withLoading(
                setLoadingCallback = {
                    _isLoadingFlow.value = it
                },
                action = {
                    val sessionId = generateRandomString(FLOW_SESSION_ID_LENGTH)
                    val firstPage = getShuffledTracksPageUseCase(sessionId)
                    playerInteractor.playFlowSession(
                        sessionId = sessionId,
                        totalCount = firstPage.count,
                        tracks = firstPage.data,
                    )
                }
            )
        }
    }

    fun onAlbumClick(album: AlbumModel) {
        navigator.forward(AlbumDetailsNavigationScreen(album))
    }

    private suspend fun loadScreenData() = HomeScreenPresentationModel(
        welcome = currentWelcomePresentationModel(),
        items = getMainPageContentUseCase().map { it.toPresentationModel() },
    )

    private fun currentWelcomePresentationModel() =
        MainPageWelcomeModel.getByHour(currentHourOfDay()).toPresentationModel()

    private fun currentHourOfDay(): Int =
        Clock.System.now()
            .toLocalDateTime(TimeZone.currentSystemDefault())
            .hour
}

