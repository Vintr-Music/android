package pw.vintr.music.artistdetails.presentation.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import pw.vintr.music.artistdetails.presentation.viewmodel.ArtistDetailsViewModel
import pw.vintr.music.core.audio.player.domain.model.state.PlayerStatusModel
import pw.vintr.music.core.domain.library.model.artist.ArtistModel
import pw.vintr.music.core.presentation.component.ScreenStateLayout
import pw.vintr.music.core.ui.kit.button.ButtonFavorite
import pw.vintr.music.core.ui.kit.button.ButtonPlayerState
import pw.vintr.music.core.ui.kit.dimen.LocalContentInsets
import pw.vintr.music.core.ui.kit.dimen.asPaddingValues
import pw.vintr.music.core.ui.kit.library.AlbumView
import pw.vintr.music.core.ui.kit.library.FIXED_TRACK_VIEW_HEIGHT
import pw.vintr.music.core.ui.kit.library.TrackView
import pw.vintr.music.core.ui.kit.library.rememberLibraryGridCellsCount
import pw.vintr.music.core.ui.kit.menu.MenuItem
import pw.vintr.music.core.ui.kit.modifier.actionHeaderBackground
import pw.vintr.music.core.ui.kit.selector.PageIndicator
import pw.vintr.music.core.ui.kit.toolbar.ToolbarRegular
import pw.vintr.music.core.ui.kit.toolbar.ToolbarWithArtwork
import pw.vintr.music.core.ui.kit.toolbar.collapsing.CollapsingLayout
import pw.vintr.music.core.ui.kit.toolbar.collapsing.ScrollStrategy
import pw.vintr.music.core.ui.kit.toolbar.collapsing.rememberCollapsingLayoutState
import pw.vintr.music.core.ui.resources.Res as CoreUiRes
import pw.vintr.music.core.ui.resources.albums_title
import pw.vintr.music.core.ui.resources.ic_album
import pw.vintr.music.core.ui.resources.ic_forward
import pw.vintr.music.core.ui.resources.ic_track
import pw.vintr.music.core.ui.resources.tracks_title
import pw.vintr.music.core.ui.theme.Gilroy36
import pw.vintr.music.core.ui.theme.VintrMusicExtendedTheme
import pw.vintr.music.core.ui.tools.extension.Empty
import pw.vintr.music.core.ui.tools.extension.escapePadding

private const val KEY_TRACKS_HEADER = "tracks-header"
private const val KEY_TRACKS = "tracks"
private const val KEY_ALBUMS_HEADER = "albums-header"

private const val TRACKS_ON_PAGE_COUNT = 3
private const val TRACKS_PAGE_COUNT = 4
private const val PREVIEW_TRACKS_COUNT = TRACKS_PAGE_COUNT * TRACKS_ON_PAGE_COUNT

@Composable
internal fun ArtistDetailsScreen(
    artist: ArtistModel,
    viewModel: ArtistDetailsViewModel = koinViewModel {
        parametersOf(artist)
    },
) {
    val screenState = viewModel.screenState.collectAsState()
    val artistPlayingState = viewModel.artistPlayingState.collectAsState()

    val collapsingLayoutState = rememberCollapsingLayoutState()
    val cellsCount = rememberLibraryGridCellsCount()
    val contentInsets = LocalContentInsets.current

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopStart,
    ) {
        ScreenStateLayout(
            state = screenState.value,
            toolbar = {
                ToolbarRegular(
                    title = String.Empty,
                    onBackPressed = { viewModel.navigateBack() },
                )
            },
            errorRetryAction = { viewModel.loadData() },
        ) { state ->
            val screenData = state.data
            val tracksChunks = screenData.tracksPage.data
                .take(PREVIEW_TRACKS_COUNT)
                .chunked(TRACKS_ON_PAGE_COUNT)
            val pagerState = rememberPagerState(
                pageCount = { TRACKS_PAGE_COUNT },
            )

            CollapsingLayout(
                modifier = Modifier.fillMaxSize(),
                state = collapsingLayoutState,
                scrollStrategy = ScrollStrategy.ExitUntilCollapsed,
                toolbar = {
                    ToolbarWithArtwork(
                        state = collapsingLayoutState,
                        artworkUrl = screenData.artist.artworkUrl,
                        mediaName = screenData.title,
                        titleSlot = {
                            Row(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .fillMaxWidth()
                                    .padding(
                                        start = 20.dp + contentInsets.start,
                                        end = 20.dp + contentInsets.end,
                                    )
                                    .pin(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    modifier = Modifier.weight(1f),
                                    text = screenData.title,
                                    style = Gilroy36,
                                    color = VintrMusicExtendedTheme.colors.textRegular,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        },
                        onBackPressed = { viewModel.navigateBack() },
                    )
                },
            ) {
                val playingState = artistPlayingState.value

                LazyVerticalGrid(
                    modifier = Modifier.fillMaxSize(),
                    columns = GridCells.Fixed(cellsCount),
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                    horizontalArrangement = Arrangement.spacedBy(20.dp),
                    contentPadding = contentInsets.asPaddingValues(
                        top = 0.dp,
                        base = 20.dp,
                    ),
                ) {
                    stickyHeader {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .escapePadding(horizontal = 20.dp)
                                .actionHeaderBackground()
                                .padding(
                                    top = 20.dp,
                                    bottom = 4.dp,
                                    start = 20.dp,
                                    end = 20.dp,
                                ),
                        ) {
                            ButtonFavorite(
                                modifier = Modifier
                                    .padding(start = 76.dp)
                                    .align(Alignment.CenterStart)
                                    .alpha(collapsingLayoutState.toolbarState.progress),
                                isFavorite = screenData.isFavorite,
                            ) {
                                if (screenData.isFavorite) {
                                    viewModel.removeFromFavorites()
                                } else {
                                    viewModel.addToFavorites()
                                }
                            }

                            val horizontalBias = -collapsingLayoutState.toolbarState.progress
                            val isPlaying = playingState.playerStatus == PlayerStatusModel.PLAYING
                            val isLoading = playingState.playerStatus == PlayerStatusModel.LOADING

                            ButtonPlayerState(
                                modifier = Modifier.align(
                                    BiasAlignment(
                                        horizontalBias = horizontalBias,
                                        verticalBias = 1f,
                                    ),
                                ),
                                isPlaying = isPlaying,
                                isLoading = isLoading,
                                onClick = {
                                    when (playingState.playerStatus) {
                                        PlayerStatusModel.IDLE -> viewModel.playArtist()
                                        PlayerStatusModel.PAUSED -> viewModel.resumeArtist()
                                        PlayerStatusModel.PLAYING -> viewModel.pauseArtist()
                                        else -> Unit
                                    }
                                },
                            )
                        }
                    }

                    item(
                        key = KEY_TRACKS_HEADER,
                        span = { GridItemSpan(cellsCount) },
                    ) {
                        MenuItem(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { viewModel.openAllTracks() }
                                .padding(vertical = 8.dp),
                            title = stringResource(CoreUiRes.string.tracks_title),
                            leading = {
                                Icon(
                                    modifier = Modifier.size(20.dp),
                                    painter = painterResource(CoreUiRes.drawable.ic_track),
                                    tint = VintrMusicExtendedTheme.colors.textRegular,
                                    contentDescription = null,
                                )
                            },
                            trailing = {
                                Icon(
                                    modifier = Modifier.size(20.dp),
                                    painter = painterResource(CoreUiRes.drawable.ic_forward),
                                    tint = VintrMusicExtendedTheme.colors.textRegular,
                                    contentDescription = null,
                                )
                            },
                        )
                    }
                    item(
                        key = KEY_TRACKS,
                        span = { GridItemSpan(cellsCount) },
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            HorizontalPager(
                                modifier = Modifier.escapePadding(20.dp),
                                state = pagerState,
                                pageSpacing = 4.dp,
                            ) { page ->
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    val tracks = tracksChunks.getOrElse(page) { emptyList() }

                                    tracks.forEachIndexed { index, track ->
                                        TrackView(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(FIXED_TRACK_VIEW_HEIGHT.dp),
                                            title = track.metadata.title,
                                            artist = track.metadata.artist,
                                            durationText = track.format.durationFormat,
                                            artworkUrl = track.artworkUrl,
                                            fixedHeight = true,
                                            isPlaying = playingState.playingTrack == track,
                                            onMoreClick = { viewModel.openTrackAction(track) },
                                            onClick = {
                                                val trackIndex =
                                                    (page * TRACKS_ON_PAGE_COUNT) + index
                                                viewModel.playArtist(trackIndex)
                                            },
                                        )
                                    }
                                }
                            }
                            Spacer(Modifier.height(16.dp))
                            PageIndicator(
                                modifier = Modifier.align(Alignment.CenterHorizontally),
                                pageCount = TRACKS_PAGE_COUNT,
                                selectedPageIndex = pagerState.currentPage,
                            )
                        }
                    }

                    item(
                        key = KEY_ALBUMS_HEADER,
                        span = { GridItemSpan(cellsCount) },
                    ) {
                        MenuItem(
                            modifier = Modifier.padding(vertical = 8.dp),
                            title = stringResource(CoreUiRes.string.albums_title),
                            leading = {
                                Icon(
                                    modifier = Modifier.size(20.dp),
                                    painter = painterResource(CoreUiRes.drawable.ic_album),
                                    tint = VintrMusicExtendedTheme.colors.textRegular,
                                    contentDescription = null,
                                )
                            },
                        )
                    }
                    items(
                        items = screenData.albums,
                        key = { it.id },
                    ) { album ->
                        AlbumView(
                            artworkUrl = album.artworkUrl,
                            name = album.name,
                            artistName = album.artist.name,
                            year = album.year,
                            onClick = { viewModel.onAlbumClick(album) },
                        )
                    }
                }
            }
        }
    }
}
