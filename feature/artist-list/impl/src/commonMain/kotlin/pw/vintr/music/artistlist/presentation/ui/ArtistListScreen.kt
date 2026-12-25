package pw.vintr.music.artistlist.presentation.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import pw.vintr.music.artistlist.presentation.viewmodel.ArtistListViewModel
import pw.vintr.music.core.presentation.base.isRefreshing
import pw.vintr.music.core.presentation.component.ScreenStateLayout
import pw.vintr.music.core.ui.kit.dimen.LocalContentInsets
import pw.vintr.music.core.ui.kit.dimen.asPaddingValues
import pw.vintr.music.core.ui.kit.library.ArtistView
import pw.vintr.music.core.ui.kit.library.rememberLibraryGridCells
import pw.vintr.music.core.ui.kit.scaffold.VintrScaffold
import pw.vintr.music.core.ui.kit.toolbar.ToolbarRegular
import pw.vintr.music.feature.artist.list.impl.resources.Res
import pw.vintr.music.feature.artist.list.impl.resources.all_artists

@Composable
internal fun ArtistListScreen(
    viewModel: ArtistListViewModel = koinViewModel(),
) {
    val contentInsets = LocalContentInsets.current

    val screenState = viewModel.screenState.collectAsState()

    VintrScaffold(
        modifier = Modifier
            .background(MaterialTheme.colorScheme.background)
            .fillMaxSize(),
        topBar = {
            ToolbarRegular(
                title = stringResource(Res.string.all_artists),
                onBackPressed = { viewModel.navigateBack() },
            )
        },
        refreshing = screenState.value.isRefreshing,
        onRefresh = { viewModel.refreshData() },
    ) {
        ScreenStateLayout(
            state = screenState.value,
            errorRetryAction = { viewModel.loadData() },
        ) { state ->
            val artistList = state.data

            LazyVerticalGrid(
                modifier = Modifier.fillMaxSize(),
                columns = rememberLibraryGridCells(),
                verticalArrangement = Arrangement.spacedBy(20.dp),
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                contentPadding = contentInsets.asPaddingValues(base = 20.dp),
            ) {
                items(
                    items = artistList,
                    key = { artist -> artist.name },
                ) { artist ->
                    ArtistView(
                        artworkUrl = artist.artworkUrl,
                        name = artist.name,
                        onClick = { viewModel.onArtistClick(artist) },
                    )
                }
            }
        }
    }
}
