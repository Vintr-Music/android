package pw.vintr.music.playlist.edit.presentation.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import pw.vintr.music.core.navigation.navigator.NavigatorType
import pw.vintr.music.core.presentation.component.ScreenStateLayout
import pw.vintr.music.core.ui.kit.button.ButtonSecondary
import pw.vintr.music.core.ui.kit.button.ButtonSimpleIcon
import pw.vintr.music.core.ui.kit.input.AppTextField
import pw.vintr.music.core.ui.kit.library.TrackView
import pw.vintr.music.core.ui.kit.toolbar.ToolbarRegular
import pw.vintr.music.core.ui.resources.Res as CoreUiRes
import pw.vintr.music.core.ui.resources.ic_close
import pw.vintr.music.core.ui.resources.ic_drag
import pw.vintr.music.core.ui.theme.VintrMusicExtendedTheme
import pw.vintr.music.core.ui.tools.compose.rememberBottomSheetNestedScrollInterceptor
import pw.vintr.music.feature.playlist.impl.resources.Res
import pw.vintr.music.feature.playlist.impl.resources.common_save
import pw.vintr.music.feature.playlist.impl.resources.playlist_description
import pw.vintr.music.feature.playlist.impl.resources.playlist_description_hint
import pw.vintr.music.feature.playlist.impl.resources.playlist_edit
import pw.vintr.music.feature.playlist.impl.resources.playlist_name
import pw.vintr.music.feature.playlist.impl.resources.playlist_name_hint
import pw.vintr.music.playlist.edit.presentation.viewmodel.PlaylistEditViewModel
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyListState

private const val KEY_NAME = "name"
private const val KEY_DESCRIPTION = "description"

@Composable
internal fun PlaylistEditScreen(
    playlistId: String,
    viewModel: PlaylistEditViewModel = koinViewModel { parametersOf(playlistId) },
) {
    Scaffold(
        modifier = Modifier
            .background(MaterialTheme.colorScheme.background)
            .fillMaxSize(),
        topBar = {
            ToolbarRegular(
                title = stringResource(Res.string.playlist_edit),
                showBackButton = false,
                trailing = {
                    ButtonSimpleIcon(
                        icon = CoreUiRes.drawable.ic_close,
                        onClick = { viewModel.navigateBack(NavigatorType.Root) },
                    )
                },
            )
        },
    ) { scaffoldPadding ->
        val screenState = viewModel.screenState.collectAsState()

        ScreenStateLayout(
            modifier = Modifier.padding(scaffoldPadding),
            state = screenState.value,
            errorRetryAction = { viewModel.loadData() },
            loaded = { state ->
                val screenData = state.data

                fun Int.toPosition() = (this - 2).coerceAtLeast(minimumValue = 0)

                val lazyListState = rememberLazyListState()
                val reorderableLazyColumnState = rememberReorderableLazyListState(
                    lazyListState,
                ) { from, to ->
                    viewModel.reorder(from.index.toPosition(), to.index.toPosition())
                }

                Column(
                    modifier = Modifier
                        .nestedScroll(rememberBottomSheetNestedScrollInterceptor(lazyListState))
                        .fillMaxSize()
                        .imePadding()
                        .padding(scaffoldPadding),
                ) {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        contentPadding = PaddingValues(vertical = 20.dp),
                        state = lazyListState,
                    ) {
                        item(key = KEY_NAME) {
                            AppTextField(
                                modifier = Modifier.padding(horizontal = 20.dp),
                                label = stringResource(Res.string.playlist_name),
                                hint = stringResource(Res.string.playlist_name_hint),
                                value = screenData.name,
                                onValueChange = { viewModel.changeName(it) },
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Text,
                                    capitalization = KeyboardCapitalization.Sentences,
                                    imeAction = ImeAction.Next,
                                ),
                            )
                        }

                        item(key = KEY_DESCRIPTION) {
                            AppTextField(
                                modifier = Modifier
                                    .padding(horizontal = 20.dp)
                                    .padding(bottom = 12.dp),
                                label = stringResource(Res.string.playlist_description),
                                hint = stringResource(Res.string.playlist_description_hint),
                                value = screenData.description,
                                onValueChange = { viewModel.changeDescription(it) },
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Text,
                                    capitalization = KeyboardCapitalization.Sentences,
                                    imeAction = ImeAction.Done,
                                ),
                            )
                        }

                        items(
                            items = screenData.records,
                            key = { item -> item.id },
                        ) { item ->
                            ReorderableItem(
                                reorderableLazyColumnState,
                                key = item.id,
                            ) {
                                TrackView(
                                    title = item.track.metadata.title,
                                    artist = item.track.metadata.artist,
                                    durationText = item.track.format.durationFormat,
                                    artworkUrl = item.track.artworkUrl,
                                    trailingAction = {
                                        Icon(
                                            modifier = Modifier.draggableHandle(),
                                            painter = painterResource(CoreUiRes.drawable.ic_drag),
                                            tint = VintrMusicExtendedTheme.colors.textRegular,
                                            contentDescription = null,
                                        )
                                    },
                                )
                            }
                        }
                    }
                    ButtonSecondary(
                        modifier = Modifier.padding(horizontal = 20.dp),
                        text = stringResource(Res.string.common_save),
                        enabled = screenData.canBeSaved,
                        onClick = { viewModel.savePlaylist() },
                    )
                    Spacer(modifier = Modifier.height(32.dp))
                }
            },
        )
    }
}
