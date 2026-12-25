package pw.vintr.music.favorite.albumfavoritelist.presentation.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import pw.vintr.music.core.ui.kit.scaffold.VintrScaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import pw.vintr.music.core.presentation.base.isRefreshing
import pw.vintr.music.core.presentation.component.ScreenStateLayout
import pw.vintr.music.core.ui.kit.dimen.LocalContentInsets
import pw.vintr.music.core.ui.kit.dimen.asPaddingValues
import pw.vintr.music.core.ui.kit.library.AlbumView
import pw.vintr.music.core.ui.kit.library.rememberLibraryGridCells
import pw.vintr.music.core.ui.kit.state.EmptyState
import pw.vintr.music.core.ui.kit.toolbar.ToolbarRegular
import pw.vintr.music.feature.favorite.album.favorite.list.impl.resources.Res
import pw.vintr.music.feature.favorite.album.favorite.list.impl.resources.favorite_albums
import pw.vintr.music.feature.favorite.album.favorite.list.impl.resources.favorite_albums_empty
import pw.vintr.music.favorite.albumfavoritelist.presentation.viewmodel.AlbumFavoriteListViewModel

@Composable
internal fun AlbumFavoriteListScreen(
    viewModel: AlbumFavoriteListViewModel = koinViewModel()
) {
    val contentInsets = LocalContentInsets.current

    val screenState = viewModel.screenState.collectAsState()

    VintrScaffold(
        modifier = Modifier
            .background(MaterialTheme.colorScheme.background)
            .fillMaxSize(),
        topBar = {
            ToolbarRegular(
                title = stringResource(Res.string.favorite_albums),
                onBackPressed = { viewModel.navigateBack() }
            )
        },
        refreshing = screenState.value.isRefreshing,
        onRefresh = { viewModel.refreshData() },
    ) {
        ScreenStateLayout(
            state = screenState.value,
            errorRetryAction = { viewModel.loadData() },
            empty = {
                EmptyState(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    text = stringResource(Res.string.favorite_albums_empty),
                )
            },
            loaded = { state ->
                val albumList = state.data

                LazyVerticalGrid(
                    modifier = Modifier.fillMaxSize(),
                    columns = rememberLibraryGridCells(),
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                    horizontalArrangement = Arrangement.spacedBy(20.dp),
                    contentPadding = contentInsets.asPaddingValues(base = 20.dp),
                ) {
                    items(
                        items = albumList,
                        key = { album -> album.id }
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
        )
    }
}
