package pw.vintr.music.home.presentation.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel
import pw.vintr.music.core.audio.player.domain.model.state.PlayerStatusModel
import pw.vintr.music.core.presentation.component.ScreenStateLayout
import pw.vintr.music.core.ui.kit.dimen.LocalContentInsets
import pw.vintr.music.core.ui.kit.layout.PullRefreshLayout
import pw.vintr.music.core.ui.kit.library.AlbumView
import pw.vintr.music.core.ui.kit.library.rememberLibraryGridCellsCount
import pw.vintr.music.core.ui.kit.toolbar.collapsing.CollapsingLayout
import pw.vintr.music.core.ui.kit.toolbar.collapsing.LocalCollapsingScrollConnection
import pw.vintr.music.core.ui.kit.toolbar.collapsing.ScrollStrategy
import pw.vintr.music.core.ui.kit.toolbar.collapsing.collapsingToolbarScrollConnection
import pw.vintr.music.core.ui.kit.toolbar.collapsing.rememberCollapsingLayoutState
import pw.vintr.music.core.ui.theme.Gilroy18
import pw.vintr.music.core.ui.theme.VintrMusicExtendedTheme
import pw.vintr.music.home.presentation.ui.component.HomeHeader
import pw.vintr.music.home.presentation.viewmodel.HomeViewModel

@OptIn(ExperimentalMaterialApi::class)
@Composable
internal fun HomeScreen(
    viewModel: HomeViewModel = koinViewModel()
) {
    val coroutineScope = rememberCoroutineScope()

    val screenState = viewModel.screenState.collectAsState()
    val visualizerData = viewModel.visualizerState.collectAsState()
    val flowPlayingState = viewModel.flowPlayingState.collectAsState()

    val collapsingLayoutState = rememberCollapsingLayoutState()
    val cellsCount = rememberLibraryGridCellsCount()
    val gridState = rememberLazyGridState()
    val contentInsets = LocalContentInsets.current

    LifecycleResumeEffect(Unit) {
        viewModel.refreshWelcome()
        onPauseOrDispose {}
    }

    Box(
        modifier = Modifier
            .background(MaterialTheme.colorScheme.background)
            .fillMaxSize()
    ) {
        ScreenStateLayout(
            state = screenState.value,
            errorRetryAction = { viewModel.loadData() },
        ) { state ->
            val screenData = state.data
            val pullRefreshState = rememberPullRefreshState(
                refreshing = state.isRefreshing,
                onRefresh = { viewModel.refreshData() }
            )

            PullRefreshLayout(
                state = pullRefreshState,
                refreshing = state.isRefreshing
            ) {
                CollapsingLayout(
                    modifier = Modifier.fillMaxSize(),
                    state = collapsingLayoutState,
                    scrollStrategy = ScrollStrategy.ExitUntilCollapsed,
                    contentScrollState = gridState,
                    toolbar = {
                        val nestedScrollConnection = LocalCollapsingScrollConnection.current

                        HomeHeader(
                            modifier = Modifier
                                .collapsingToolbarScrollConnection(
                                    coroutineScope = coroutineScope,
                                    connection = nestedScrollConnection
                                ),
                            collapsingState = collapsingLayoutState,
                            welcomeState = screenData.welcome,
                            flowPlayingState = flowPlayingState.value,
                            visualizerState = visualizerData.value,
                            onHeaderSizeChanged = {
                                if (collapsingLayoutState.toolbarState.progress != 0f) {
                                    coroutineScope.launch {
                                        collapsingLayoutState.toolbarState.expand()
                                    }
                                }
                            },
                            onChangeFlowPlayerState = {
                                when (flowPlayingState.value.playerStatus) {
                                    PlayerStatusModel.IDLE,
                                    PlayerStatusModel.PAUSED -> {
                                        viewModel.playFlow()
                                    }
                                    PlayerStatusModel.PLAYING -> {
                                        viewModel.pauseFlow()
                                    }
                                    else -> Unit
                                }
                            },
                            onShuffleFlowClick = {
                                viewModel.playNewFlow()
                            }
                        )
                    }
                ) {
                    LazyVerticalGrid(
                        modifier = Modifier.fillMaxSize(),
                        state = gridState,
                        columns = GridCells.Fixed(cellsCount),
                        verticalArrangement = Arrangement.spacedBy(20.dp),
                        horizontalArrangement = Arrangement.spacedBy(20.dp),
                        contentPadding = PaddingValues(
                            start = 20.dp + contentInsets.start,
                            top = 20.dp,
                            end = 20.dp + contentInsets.end,
                            bottom = 20.dp + contentInsets.bottom,
                        )
                    ) {
                        screenData.items.forEach { item ->
                            item(
                                key = item.artist,
                                span = { GridItemSpan(currentLineSpan = cellsCount) },
                            ) {
                                Text(
                                    text = item.artist,
                                    style = Gilroy18,
                                    color = VintrMusicExtendedTheme.colors.textRegular,
                                )
                            }
                            items(
                                items = item.albums,
                                key = { it.id }
                            ) { album ->
                                AlbumView(
                                    artworkUrl = album.artworkUrl,
                                    name = album.name,
                                    artistName = album.artist.name,
                                    year = album.year,
                                    onClick = { viewModel.onAlbumClick(album) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
