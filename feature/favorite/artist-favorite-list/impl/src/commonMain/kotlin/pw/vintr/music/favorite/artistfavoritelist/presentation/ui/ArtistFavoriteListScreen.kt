package pw.vintr.music.favorite.artistfavoritelist.presentation.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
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
import pw.vintr.music.core.presentation.component.ScreenStateLayout
import pw.vintr.music.core.ui.kit.dimen.LocalContentInsets
import pw.vintr.music.core.ui.kit.dimen.asPaddingValues
import pw.vintr.music.core.ui.kit.layout.PullRefreshLayout
import pw.vintr.music.core.ui.kit.library.ArtistView
import pw.vintr.music.core.ui.kit.library.rememberLibraryGridCells
import pw.vintr.music.core.ui.kit.state.EmptyState
import pw.vintr.music.core.ui.kit.toolbar.ToolbarRegular
import pw.vintr.music.core.ui.tools.extension.scaffoldPadding
import pw.vintr.music.feature.favorite.artist.favorite.list.impl.resources.Res
import pw.vintr.music.feature.favorite.artist.favorite.list.impl.resources.favorite_artists
import pw.vintr.music.feature.favorite.artist.favorite.list.impl.resources.favorite_artists_empty
import pw.vintr.music.favorite.artistfavoritelist.presentation.viewmodel.ArtistFavoriteListViewModel

@OptIn(ExperimentalMaterialApi::class)
@Composable
internal fun ArtistFavoriteListScreen(
    viewModel: ArtistFavoriteListViewModel = koinViewModel()
) {
    val contentInsets = LocalContentInsets.current

    Scaffold(
        modifier = Modifier
            .background(MaterialTheme.colorScheme.background)
            .fillMaxSize(),
        topBar = {
            ToolbarRegular(
                title = stringResource(Res.string.favorite_artists),
                onBackPressed = { viewModel.navigateBack() }
            )
        },
    ) { scaffoldPadding ->
        val screenState = viewModel.screenState.collectAsState()

        ScreenStateLayout(
            modifier = Modifier.padding(scaffoldPadding),
            state = screenState.value,
            errorRetryAction = { viewModel.loadData() },
            empty = {
                EmptyState(
                    modifier = Modifier
                        .fillMaxSize()
                        .scaffoldPadding(scaffoldPadding)
                        .verticalScroll(rememberScrollState()),
                    text = stringResource(Res.string.favorite_artists_empty),
                )
            },
            loaded = { state ->
                val artistList = state.data
                val pullRefreshState = rememberPullRefreshState(
                    refreshing = state.isRefreshing,
                    onRefresh = { viewModel.refreshData() }
                )

                PullRefreshLayout(
                    modifier = Modifier
                        .scaffoldPadding(scaffoldPadding),
                    state = pullRefreshState,
                    refreshing = state.isRefreshing
                ) {
                    LazyVerticalGrid(
                        modifier = Modifier
                            .fillMaxSize(),
                        columns = rememberLibraryGridCells(),
                        verticalArrangement = Arrangement.spacedBy(20.dp),
                        horizontalArrangement = Arrangement.spacedBy(20.dp),
                        contentPadding = contentInsets.asPaddingValues(base = 20.dp),
                    ) {
                        items(
                            items = artistList,
                            key = { artist -> artist.name }
                        ) { artist ->
                            ArtistView(
                                artworkUrl = artist.artworkUrl,
                                name = artist.name,
                                onClick = { viewModel.onArtistClick(artist) }
                            )
                        }
                    }
                }
            }
        )
    }
}
