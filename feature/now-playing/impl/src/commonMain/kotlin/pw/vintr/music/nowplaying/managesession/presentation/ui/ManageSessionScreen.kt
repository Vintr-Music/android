package pw.vintr.music.nowplaying.managesession.presentation.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import pw.vintr.music.core.navigation.navigator.NavigatorType
import pw.vintr.music.core.ui.kit.button.ButtonSimpleIcon
import pw.vintr.music.core.ui.kit.library.TrackView
import pw.vintr.music.core.ui.kit.toolbar.ToolbarRegular
import pw.vintr.music.core.ui.resources.Res as CoreUiRes
import pw.vintr.music.core.ui.resources.ic_close
import pw.vintr.music.core.ui.resources.ic_drag
import pw.vintr.music.core.ui.theme.VintrMusicExtendedTheme
import pw.vintr.music.core.ui.tools.compose.rememberBottomSheetNestedScrollInterceptor
import pw.vintr.music.feature.now.playing.impl.resources.Res
import pw.vintr.music.feature.now.playing.impl.resources.now_playing
import pw.vintr.music.nowplaying.managesession.presentation.viewmodel.ManageSessionViewModel
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyListState

@Composable
internal fun ManageSessionScreen(
    viewModel: ManageSessionViewModel = koinViewModel(),
) {
    val lazyListState = rememberLazyListState()
    val reorderableLazyListState = rememberReorderableLazyListState(
        lazyListState,
    ) { from, to -> viewModel.reorder(from.index, to.index) }

    Scaffold(
        modifier = Modifier
            .nestedScroll(rememberBottomSheetNestedScrollInterceptor(lazyListState))
            .background(MaterialTheme.colorScheme.background)
            .fillMaxSize(),
        topBar = {
            ToolbarRegular(
                title = stringResource(Res.string.now_playing),
                showBackButton = false,
                trailing = {
                    ButtonSimpleIcon(
                        icon = CoreUiRes.drawable.ic_close,
                        onClick = { viewModel.navigateBack(NavigatorType.Root) },
                    )
                },
            )
        },
    ) { padding ->
        val screenData = viewModel.screenState.collectAsState()
        val sessionIsEmpty = screenData.value.uiTracks.isEmpty()

        LaunchedEffect(key1 = sessionIsEmpty) {
            if (!sessionIsEmpty) {
                val currentTrackIndex = screenData.value.uiTracks
                    .indexOfFirst { wrapper -> screenData.value.currentTrack == wrapper.track }

                if (currentTrackIndex != -1) {
                    lazyListState.scrollToItem(currentTrackIndex)
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            state = lazyListState,
        ) {
            itemsIndexed(
                items = screenData.value.uiTracks,
                key = { _, wrapper -> wrapper.listUUID },
            ) { index, wrapper ->
                ReorderableItem(
                    reorderableLazyListState,
                    key = wrapper.listUUID,
                ) {
                    TrackView(
                        title = wrapper.track.metadata.title,
                        artist = wrapper.track.metadata.artist,
                        durationText = wrapper.track.format.durationFormat,
                        artworkUrl = wrapper.track.artworkUrl,
                        isPlaying = screenData.value.currentTrack == wrapper.track,
                        trailingAction = {
                            Icon(
                                modifier = Modifier.draggableHandle(
                                    onDragStopped = { viewModel.saveReorder() },
                                ),
                                painter = painterResource(CoreUiRes.drawable.ic_drag),
                                tint = VintrMusicExtendedTheme.colors.textRegular,
                                contentDescription = null,
                            )
                        },
                        onClick = { viewModel.seekToTrack(index) },
                    )
                }
            }
        }
    }
}