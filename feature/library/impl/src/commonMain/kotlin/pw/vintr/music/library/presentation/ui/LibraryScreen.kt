package pw.vintr.music.library.presentation.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.Icon
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import pw.vintr.music.core.presentation.component.ScreenStateLayout
import pw.vintr.music.core.ui.kit.dimen.LocalContentInsets
import pw.vintr.music.core.ui.kit.dimen.asPaddingValues
import pw.vintr.music.core.ui.kit.layout.PullRefreshLayout
import pw.vintr.music.core.ui.kit.library.ArtistView
import pw.vintr.music.core.ui.kit.menu.MenuItem
import pw.vintr.music.core.ui.resources.Res as CoreUiRes
import pw.vintr.music.core.ui.resources.ic_artist
import pw.vintr.music.core.ui.resources.ic_forward
import pw.vintr.music.core.ui.resources.ic_library
import pw.vintr.music.core.ui.theme.Gilroy12
import pw.vintr.music.core.ui.theme.Gilroy14
import pw.vintr.music.core.ui.theme.RubikMedium16
import pw.vintr.music.core.ui.theme.VintrMusicExtendedTheme
import pw.vintr.music.feature.library.impl.resources.Res
import pw.vintr.music.feature.library.impl.resources.all_artists
import pw.vintr.music.feature.library.impl.resources.library_personal
import pw.vintr.music.library.presentation.model.PersonalLibraryItem
import pw.vintr.music.library.presentation.viewmodel.LibraryViewModel

private const val MENU_ITEM_LIBRARY = "item-library"
private const val MENU_ITEM_ALL_ARTISTS = "item-artists"

@OptIn(ExperimentalMaterialApi::class)
@Composable
internal fun LibraryScreen(
    viewModel: LibraryViewModel = koinViewModel()
) {
    val contentInsets = LocalContentInsets.current

    Box(
        modifier = Modifier
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .fillMaxSize()
    ) {
        val screenState = viewModel.screenState.collectAsState()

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
                LazyVerticalGrid(
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.background)
                        .fillMaxSize(),
                    columns = GridCells.Fixed(count = 6),
                    contentPadding = contentInsets.asPaddingValues(base = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item(
                        key = MENU_ITEM_LIBRARY,
                        span = { GridItemSpan(currentLineSpan = 6) }
                    ) {
                        MenuItem(
                            modifier = Modifier.padding(vertical = 8.dp),
                            title = stringResource(Res.string.library_personal),
                            titleStyle = RubikMedium16,
                            leading = {
                                Icon(
                                    modifier = Modifier.size(20.dp),
                                    painter = painterResource(CoreUiRes.drawable.ic_library),
                                    tint = VintrMusicExtendedTheme.colors.textRegular,
                                    contentDescription = null,
                                )
                            },
                        )
                    }

                    items(
                        items = screenData.personalLibraryItems,
                        span = { GridItemSpan(currentLineSpan = 3) },
                        key = { it }
                    ) { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(4.dp))
                                .background(VintrMusicExtendedTheme.colors.cardBackground)
                                .clickable {
                                    when (item) {
                                        PersonalLibraryItem.ARTISTS -> {
                                            viewModel.openFavoriteArtists()
                                        }

                                        PersonalLibraryItem.ALBUMS -> {
                                            viewModel.openFavoriteAlbums()
                                        }

                                        PersonalLibraryItem.PLAYLISTS -> {
                                            viewModel.openPlaylists()
                                        }
                                    }
                                }
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                modifier = Modifier.size(20.dp),
                                painter = painterResource(item.iconRes),
                                tint = VintrMusicExtendedTheme.colors.textRegular,
                                contentDescription = null
                            )
                            Text(
                                text = stringResource(item.titleRes),
                                style = Gilroy14,
                                color = VintrMusicExtendedTheme.colors.textRegular,
                            )
                        }
                    }

                    item(
                        key = MENU_ITEM_ALL_ARTISTS,
                        span = { GridItemSpan(currentLineSpan = 6) }
                    ) {
                        MenuItem(
                            modifier = Modifier
                                .padding(top = 16.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { viewModel.openAllArtists() }
                                .padding(vertical = 8.dp),
                            title = stringResource(Res.string.all_artists),
                            titleStyle = RubikMedium16,
                            leading = {
                                Icon(
                                    modifier = Modifier.size(20.dp),
                                    painter = painterResource(CoreUiRes.drawable.ic_artist),
                                    tint = VintrMusicExtendedTheme.colors.textRegular,
                                    contentDescription = null,
                                )
                            },
                            trailing = {
                                Icon(
                                    modifier = Modifier.size(20.dp),
                                    painter = painterResource(CoreUiRes.drawable.ic_forward),
                                    tint = VintrMusicExtendedTheme.colors.textRegular,
                                    contentDescription = null
                                )
                            }
                        )
                    }

                    items(
                        items = screenData.artists,
                        span = { GridItemSpan(currentLineSpan = 2) },
                        key = { artist -> artist.name }
                    ) { artist ->
                        ArtistView(
                            modifier = Modifier.padding(4.dp),
                            artworkUrl = artist.artworkUrl,
                            name = artist.name,
                            textStyle = Gilroy12,
                            onClick = { viewModel.openArtist(artist) }
                        )
                    }
                }
            }
        }
    }
}
