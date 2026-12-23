package pw.vintr.music.playlist.list.presentation.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import pw.vintr.music.core.presentation.base.BaseScreenState
import pw.vintr.music.core.presentation.component.ScreenStateLayout
import pw.vintr.music.core.ui.kit.button.ButtonRegular
import pw.vintr.music.core.ui.kit.button.ButtonSimpleIcon
import pw.vintr.music.core.ui.kit.dimen.LocalContentInsets
import pw.vintr.music.core.ui.kit.dimen.asPaddingValues
import pw.vintr.music.core.ui.kit.layout.PullRefreshLayout
import pw.vintr.music.core.ui.kit.library.PlaylistView
import pw.vintr.music.core.ui.kit.library.rememberLibraryGridCells
import pw.vintr.music.core.ui.kit.state.EmptyState
import pw.vintr.music.core.ui.kit.toolbar.ToolbarRegular
import pw.vintr.music.core.ui.resources.Res as CoreUiRes
import pw.vintr.music.core.ui.resources.ic_add
import pw.vintr.music.core.ui.resources.ic_empty_playlist
import pw.vintr.music.core.ui.theme.Bee1
import pw.vintr.music.core.ui.tools.extension.scaffoldPadding
import pw.vintr.music.feature.playlist.impl.resources.Res
import pw.vintr.music.feature.playlist.impl.resources.library_playlists
import pw.vintr.music.feature.playlist.impl.resources.playlist_create
import pw.vintr.music.feature.playlist.impl.resources.playlist_empty
import pw.vintr.music.playlist.list.presentation.viewmodel.PlaylistListViewModel

@OptIn(ExperimentalMaterialApi::class)
@Composable
internal fun PlaylistListScreen(
    viewModel: PlaylistListViewModel = koinViewModel(),
) {
    val screenState = viewModel.screenState.collectAsState()
    val contentInsets = LocalContentInsets.current

    Scaffold(
        modifier = Modifier
            .background(MaterialTheme.colorScheme.background)
            .fillMaxSize(),
        topBar = {
            ToolbarRegular(
                title = stringResource(Res.string.library_playlists),
                onBackPressed = { viewModel.navigateBack() },
                trailing = {
                    if (screenState.value is BaseScreenState.Loaded) {
                        ButtonSimpleIcon(
                            icon = CoreUiRes.drawable.ic_add,
                            tint = Bee1,
                            onClick = { viewModel.openCreatePlaylist() },
                        )
                    }
                },
            )
        },
    ) { scaffoldPadding ->
        ScreenStateLayout(
            modifier = Modifier.padding(scaffoldPadding),
            state = screenState.value,
            errorRetryAction = { viewModel.loadData() },
            empty = {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .scaffoldPadding(scaffoldPadding)
                        .verticalScroll(rememberScrollState()),
                ) {
                    Spacer(modifier = Modifier.weight(1f))
                    EmptyState(
                        modifier = Modifier.fillMaxWidth(),
                        icon = CoreUiRes.drawable.ic_empty_playlist,
                        text = stringResource(Res.string.playlist_empty),
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    Spacer(modifier = Modifier.height(20.dp))
                    ButtonRegular(
                        modifier = Modifier.padding(
                            start = 20.dp + contentInsets.start,
                            end = 20.dp + contentInsets.end,
                        ),
                        text = stringResource(Res.string.playlist_create),
                        onClick = { viewModel.openCreatePlaylist() },
                    )
                    Spacer(modifier = Modifier.height(32.dp + contentInsets.bottom))
                }
            },
            loaded = { state ->
                val playlistList = state.data
                val pullRefreshState = rememberPullRefreshState(
                    refreshing = state.isRefreshing,
                    onRefresh = { viewModel.refreshData() },
                )

                PullRefreshLayout(
                    modifier = Modifier.scaffoldPadding(scaffoldPadding),
                    state = pullRefreshState,
                    refreshing = state.isRefreshing,
                ) {
                    LazyVerticalGrid(
                        modifier = Modifier.fillMaxSize(),
                        columns = rememberLibraryGridCells(),
                        verticalArrangement = Arrangement.spacedBy(20.dp),
                        horizontalArrangement = Arrangement.spacedBy(20.dp),
                        contentPadding = contentInsets.asPaddingValues(base = 20.dp),
                    ) {
                        items(
                            items = playlistList,
                            key = { playlist -> playlist.id },
                        ) { playlist ->
                            PlaylistView(
                                artworkUrl = playlist.artworkUrl,
                                name = playlist.name,
                                onClick = { viewModel.openPlaylist(playlist) },
                            )
                        }
                    }
                }
            },
        )
    }
}
