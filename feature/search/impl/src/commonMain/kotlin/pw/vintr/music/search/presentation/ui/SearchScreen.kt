package pw.vintr.music.search.presentation.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import pw.vintr.music.core.presentation.component.ScreenStateLayout
import pw.vintr.music.core.ui.kit.dimen.LocalContentInsets
import pw.vintr.music.core.ui.kit.input.AppTextField
import pw.vintr.music.core.ui.kit.library.AlbumView
import pw.vintr.music.core.ui.kit.library.ArtistView
import pw.vintr.music.core.ui.kit.library.TrackView
import pw.vintr.music.core.ui.kit.separator.LineSeparator
import pw.vintr.music.core.ui.resources.Res as CoreUiRes
import pw.vintr.music.core.ui.resources.albums_title
import pw.vintr.music.core.ui.resources.artists_title
import pw.vintr.music.core.ui.resources.ic_search
import pw.vintr.music.core.ui.resources.tracks_title
import pw.vintr.music.core.ui.theme.Gilroy18
import pw.vintr.music.core.ui.theme.RubikMedium16
import pw.vintr.music.core.ui.theme.VintrMusicExtendedTheme
import pw.vintr.music.core.ui.tools.compose.PlatformBackHandler
import pw.vintr.music.core.ui.tools.extension.escapePadding
import pw.vintr.music.core.ui.tools.extension.itemsSeparated
import pw.vintr.music.feature.search.impl.resources.Res
import pw.vintr.music.feature.search.impl.resources.ic_search_large
import pw.vintr.music.feature.search.impl.resources.search_no_history_hint
import pw.vintr.music.feature.search.impl.resources.search_title
import pw.vintr.music.search.presentation.model.SearchContentState
import pw.vintr.music.search.presentation.viewmodel.SearchViewModel

private const val TAG_ARTISTS_TITLE = "tag-artists-title"
private const val TAG_ALBUMS_TITLE = "tag-albums-title"
private const val TAG_TRACKS_TITLE = "tag-tracks-title"

private const val MAX_DISPLAY_ARTISTS = 6
private const val MAX_DISPLAY_ALBUMS = 6

private const val COLUMN_COUNT = 3

private const val SPACING_DP = 20

@Composable
internal fun SearchScreen(viewModel: SearchViewModel = koinViewModel()) {
    val contentInsets = LocalContentInsets.current

    Column(
        modifier = Modifier
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .fillMaxSize()
    ) {
        val contentState = viewModel.screenState.collectAsState()
        val queryState = viewModel.queryState.collectAsState()
        val playerState = viewModel.playerState.collectAsState()

        val focusRequester = remember { FocusRequester() }

        PlatformBackHandler(enabled = contentState.value.isLoaded) {
            viewModel.clearSearch()
        }

        Spacer(modifier = Modifier.height(20.dp))
        AppTextField(
            modifier = Modifier
                .padding(
                    start = SPACING_DP.dp + contentInsets.start,
                    end = SPACING_DP.dp + contentInsets.end,
                ),
            textFieldModifier = Modifier
                .focusRequester(focusRequester),
            hint = stringResource(Res.string.search_title),
            value = queryState.value,
            onValueChange = { viewModel.changeQuery(it) },
            keyboardOptions = KeyboardOptions(
                imeAction = ImeAction.Search,
                capitalization = KeyboardCapitalization.Sentences
            ),
            showClearButton = queryState.value.isNotEmpty(),
            actionOnClear = {
                viewModel.clearSearch()
                focusRequester.requestFocus()
            },
            actionOnDone = { viewModel.performSearch() },
            leadingIcon = CoreUiRes.drawable.ic_search
        )

        ScreenStateLayout(
            state = contentState.value,
            loaded = { state ->
                val screenData = state.data

                LazyVerticalGrid(
                    modifier = Modifier
                        .fillMaxSize(),
                    columns = GridCells.Fixed(count = COLUMN_COUNT),
                    verticalArrangement = Arrangement.spacedBy(SPACING_DP.dp),
                    horizontalArrangement = Arrangement.spacedBy(SPACING_DP.dp),
                    contentPadding = PaddingValues(
                        start = SPACING_DP.dp + contentInsets.start,
                        end = SPACING_DP.dp + contentInsets.end,
                        bottom = SPACING_DP.dp + contentInsets.bottom,
                    )
                ) {
                    if (screenData.artists.isNotEmpty()) {
                        item(
                            key = TAG_ARTISTS_TITLE,
                            span = { GridItemSpan(currentLineSpan = COLUMN_COUNT) }
                        ) {
                            Text(
                                modifier = Modifier.padding(top = 20.dp),
                                text = stringResource(CoreUiRes.string.artists_title),
                                style = Gilroy18,
                                color = VintrMusicExtendedTheme.colors.textRegular
                            )
                        }
                        items(
                            screenData.artists.take(MAX_DISPLAY_ARTISTS),
                            key = { it.name }
                        ) { artist ->
                            ArtistView(
                                artworkUrl = artist.artworkUrl,
                                name = artist.name,
                                onClick = { viewModel.onArtistClick(artist) }
                            )
                        }
                    }

                    if (screenData.albums.isNotEmpty()) {
                        item(
                            key = TAG_ALBUMS_TITLE,
                            span = { GridItemSpan(currentLineSpan = COLUMN_COUNT) }
                        ) {
                            Text(
                                modifier = Modifier.padding(top = 20.dp),
                                text = stringResource(CoreUiRes.string.albums_title),
                                style = Gilroy18,
                                color = VintrMusicExtendedTheme.colors.textRegular
                            )
                        }
                        items(
                            screenData.albums.take(MAX_DISPLAY_ALBUMS),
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

                    if (screenData.tracks.isNotEmpty()) {
                        item(
                            key = TAG_TRACKS_TITLE,
                            span = { GridItemSpan(currentLineSpan = COLUMN_COUNT) }
                        ) {
                            Text(
                                modifier = Modifier.padding(top = 20.dp),
                                text = stringResource(CoreUiRes.string.tracks_title),
                                style = Gilroy18,
                                color = VintrMusicExtendedTheme.colors.textRegular
                            )
                        }
                        items(
                            screenData.tracks,
                            span = { GridItemSpan(currentLineSpan = COLUMN_COUNT) },
                            key = { it.md5 }
                        ) { track ->
                            TrackView(
                                modifier = Modifier
                                    .escapePadding(horizontal = SPACING_DP.dp),
                                title = track.metadata.title,
                                artist = track.metadata.artist,
                                durationText = track.format.durationFormat,
                                artworkUrl = track.artworkUrl,
                                isPlaying = playerState.value.currentTrack == track,
                                showArtwork = true,
                                contentPadding = PaddingValues(horizontal = 20.dp),
                                onMoreClick = {
                                    viewModel.openTrackAction(track)
                                },
                                onClick = {
                                    viewModel.onTrackClicked(
                                        tracks = screenData.tracks,
                                        track = track
                                    )
                                }
                            )
                        }
                    }
                }
            },
            empty = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(
                            start = 40.dp + contentInsets.start,
                            end = 40.dp + contentInsets.end,
                            bottom = contentInsets.bottom,
                        ),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Image(
                        modifier = Modifier.size(124.dp),
                        painter = painterResource(Res.drawable.ic_search_large),
                        contentDescription = null,
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Text(
                        text = stringResource(Res.string.search_no_history_hint),
                        color = VintrMusicExtendedTheme.colors.textRegular,
                        style = Gilroy18
                    )
                }
            },
            other = { state ->
                if (state is SearchContentState.QueryHistory) {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentPadding = PaddingValues(
                            top = SPACING_DP.dp,
                            bottom = SPACING_DP.dp + contentInsets.bottom,
                        ),
                    ) {
                        itemsSeparated(
                            items = state.queries,
                            itemSeparator = { _, _ ->
                                LineSeparator(
                                    modifier = Modifier
                                        .padding(start = 20.dp + contentInsets.start)
                                )
                            },
                            itemContent = { _, query ->
                                Text(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            viewModel.changeQuery(query)
                                            viewModel.performSearch()
                                        }
                                        .padding(
                                            top = 10.dp,
                                            bottom = 10.dp,
                                            start = 20.dp + contentInsets.start,
                                            end = 20.dp + contentInsets.end,
                                        ),
                                    text = query,
                                    color = VintrMusicExtendedTheme.colors.textRegular,
                                    style = RubikMedium16
                                )
                            }
                        )
                    }
                }
            }
        )
    }
}
