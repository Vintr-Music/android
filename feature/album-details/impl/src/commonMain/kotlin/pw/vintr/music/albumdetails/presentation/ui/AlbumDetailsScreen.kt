package pw.vintr.music.albumdetails.presentation.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import pw.vintr.music.albumdetails.presentation.viewmodel.AlbumDetailsViewModel
import pw.vintr.music.core.audio.player.domain.model.state.PlayerStatusModel
import pw.vintr.music.core.domain.library.model.album.AlbumModel
import pw.vintr.music.core.presentation.component.ScreenStateLayout
import pw.vintr.music.core.ui.kit.button.ButtonFavorite
import pw.vintr.music.core.ui.kit.button.ButtonPlayerState
import pw.vintr.music.core.ui.kit.toolbar.ToolbarIconButton
import pw.vintr.music.core.ui.kit.dimen.LocalContentInsets
import pw.vintr.music.core.ui.kit.library.TrackView
import pw.vintr.music.core.ui.kit.modifier.actionHeaderBackground
import pw.vintr.music.core.ui.kit.toolbar.ToolbarRegular
import pw.vintr.music.core.ui.kit.toolbar.ToolbarWithArtwork
import pw.vintr.music.core.ui.kit.toolbar.collapsing.CollapsingLayout
import pw.vintr.music.core.ui.kit.toolbar.collapsing.ScrollStrategy
import pw.vintr.music.core.ui.kit.toolbar.collapsing.rememberCollapsingLayoutState
import pw.vintr.music.core.ui.resources.Res
import pw.vintr.music.core.ui.resources.ic_more
import pw.vintr.music.core.ui.theme.Gilroy16
import pw.vintr.music.core.ui.theme.Gilroy36
import pw.vintr.music.core.ui.theme.VintrMusicExtendedTheme
import pw.vintr.music.core.ui.tools.extension.Empty

@Composable
internal fun AlbumDetailsScreen(
    album: AlbumModel,
    viewModel: AlbumDetailsViewModel = koinViewModel { parametersOf(album) },
) {
    val screenState = viewModel.screenState.collectAsState()
    val albumPlayingState = viewModel.albumPlayingState.collectAsState()

    val collapsingLayoutState = rememberCollapsingLayoutState()
    val listState = rememberLazyListState()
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

            CollapsingLayout(
                modifier = Modifier.fillMaxSize(),
                state = collapsingLayoutState,
                scrollStrategy = ScrollStrategy.ExitUntilCollapsed,
                toolbar = {
                    ToolbarWithArtwork(
                        state = collapsingLayoutState,
                        artworkUrl = screenData.album.artworkUrl,
                        mediaName = screenData.title,
                        titleSlot = {
                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(
                                        start = 20.dp + contentInsets.start,
                                        end = 20.dp + contentInsets.end,
                                    )
                                    .pin(),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    modifier = Modifier.fillMaxWidth(),
                                    text = screenData.title,
                                    style = Gilroy36,
                                    color = VintrMusicExtendedTheme.colors.textRegular,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    modifier = Modifier.fillMaxWidth(),
                                    text = screenData.subtitle,
                                    style = Gilroy16,
                                    color = VintrMusicExtendedTheme.colors.textRegular,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        },
                        trailingSlot = {
                            ToolbarIconButton(
                                icon = Res.drawable.ic_more,
                                onClick = { viewModel.openAlbumAction() },
                                tint = VintrMusicExtendedTheme.colors.textRegular,
                            )
                        },
                        onBackPressed = { viewModel.navigateBack() },
                    )
                },
            ) {
                val albumState = albumPlayingState.value

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = contentInsets.start,
                        end = contentInsets.end,
                        bottom = contentInsets.bottom + 28.dp,
                    ),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    state = listState,
                ) {
                    stickyHeader {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .actionHeaderBackground()
                                .padding(
                                    start = 20.dp,
                                    end = 20.dp,
                                    top = 20.dp,
                                    bottom = 4.dp,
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
                            val isPlaying = albumState.playerStatus == PlayerStatusModel.PLAYING
                            val isLoading = albumState.playerStatus == PlayerStatusModel.LOADING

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
                                    when (albumState.playerStatus) {
                                        PlayerStatusModel.IDLE -> viewModel.playAlbum()
                                        PlayerStatusModel.PAUSED -> viewModel.resumeAlbum()
                                        PlayerStatusModel.PLAYING -> viewModel.pauseAlbum()
                                        else -> Unit
                                    }
                                },
                            )
                        }
                    }

                    itemsIndexed(
                        items = screenData.tracks,
                        key = { _, track -> track.md5 },
                    ) { index, track ->
                        TrackView(
                            title = track.metadata.title,
                            artist = track.metadata.artist,
                            durationText = track.format.durationFormat,
                            artworkUrl = track.artworkUrl,
                            isPlaying = albumState.playingTrack == track,
                            onMoreClick = { viewModel.openTrackAction(track) },
                            onClick = { viewModel.playAlbum(index) },
                        )
                    }
                }
            }
        }
    }
}
