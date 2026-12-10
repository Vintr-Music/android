package pw.vintr.music.playlist.actionsheet.presentation.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import coil3.request.crossfade
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import pw.vintr.music.core.ui.kit.common.ActionSheetInfoParam
import pw.vintr.music.core.ui.kit.image.playlistNoArtworkPainter
import pw.vintr.music.core.ui.kit.menu.MenuItem
import pw.vintr.music.core.ui.kit.modifier.artworkContainer
import pw.vintr.music.core.ui.kit.modifier.dialogContainer
import pw.vintr.music.core.ui.resources.Res as CoreUiRes
import pw.vintr.music.core.ui.resources.ic_add_to_queue
import pw.vintr.music.core.ui.resources.ic_delete
import pw.vintr.music.core.ui.resources.ic_edit
import pw.vintr.music.core.ui.resources.ic_play_next
import pw.vintr.music.core.ui.theme.RubikMedium16
import pw.vintr.music.core.ui.theme.RubikRegular14
import pw.vintr.music.core.ui.theme.VintrMusicExtendedTheme
import pw.vintr.music.core.ui.tools.compose.ColumnItems
import pw.vintr.music.core.ui.tools.format.DurationFormat
import pw.vintr.music.feature.playlist.impl.resources.Res
import pw.vintr.music.feature.playlist.impl.resources.add_to_queue
import pw.vintr.music.feature.playlist.impl.resources.play_next
import pw.vintr.music.feature.playlist.impl.resources.playing_time
import pw.vintr.music.feature.playlist.impl.resources.playlist_delete
import pw.vintr.music.feature.playlist.impl.resources.playlist_edit
import pw.vintr.music.feature.playlist.impl.resources.tracks_count
import pw.vintr.music.playlist.actionsheet.domain.model.PlaylistAction
import pw.vintr.music.playlist.actionsheet.presentation.entity.PlaylistActionSheetInfo
import pw.vintr.music.playlist.actionsheet.presentation.viewmodel.PlaylistActionViewModel

@Composable
internal fun PlaylistActionSheet(
    actionSheetInfo: PlaylistActionSheetInfo,
    allowedActions: List<PlaylistAction> = listOf(
        PlaylistAction.PLAY_NEXT,
        PlaylistAction.ADD_TO_QUEUE,
        PlaylistAction.EDIT_PLAYLIST,
        PlaylistAction.DELETE_PLAYLIST,
    ),
    viewModel: PlaylistActionViewModel = koinViewModel(),
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .dialogContainer(),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .size(48.dp)
                    .artworkContainer(RoundedCornerShape(4.dp)),
            ) {
                AsyncImage(
                    modifier = Modifier.fillMaxSize(),
                    model = ImageRequest.Builder(LocalPlatformContext.current)
                        .data(actionSheetInfo.playlist.artworkUrl)
                        .size(
                            width = constraints.maxWidth,
                            height = constraints.maxHeight,
                        )
                        .crossfade(enable = true)
                        .memoryCachePolicy(CachePolicy.DISABLED)
                        .diskCachePolicy(CachePolicy.DISABLED)
                        .build(),
                    contentScale = ContentScale.Crop,
                    contentDescription = null,
                    error = playlistNoArtworkPainter(),
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(
                modifier = Modifier.weight(1f),
            ) {
                Text(
                    text = actionSheetInfo.playlist.name,
                    style = RubikMedium16,
                    color = VintrMusicExtendedTheme.colors.textRegular,
                )
                if (actionSheetInfo.playlist.description.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = actionSheetInfo.playlist.description,
                        style = RubikRegular14,
                        color = VintrMusicExtendedTheme.colors.textSecondary,
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(20.dp))

        ActionSheetInfoParam(
            title = stringResource(Res.string.playing_time),
            value = DurationFormat.formatSeconds(actionSheetInfo.playDurationMillis),
        )
        Spacer(modifier = Modifier.height(8.dp))
        ActionSheetInfoParam(
            title = stringResource(Res.string.tracks_count),
            value = actionSheetInfo.tracksCount.toString(),
        )
        Spacer(modifier = Modifier.height(20.dp))

        ColumnItems(
            items = allowedActions,
            spacing = 8.dp,
        ) { action ->
            MenuItem(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable {
                        when (action) {
                            PlaylistAction.PLAY_NEXT -> viewModel.playNext()
                            PlaylistAction.ADD_TO_QUEUE -> viewModel.addToQueue()
                            PlaylistAction.EDIT_PLAYLIST -> viewModel.editPlaylist()
                            PlaylistAction.DELETE_PLAYLIST -> viewModel.deletePlaylist()
                        }
                    }
                    .padding(vertical = 8.dp),
                title = stringResource(action.titleRes()),
                titleStyle = RubikMedium16,
                leading = {
                    Icon(
                        modifier = Modifier.size(20.dp),
                        painter = painterResource(action.iconRes()),
                        tint = VintrMusicExtendedTheme.colors.textRegular,
                        contentDescription = null,
                    )
                },
            )
        }
    }
}

private fun PlaylistAction.titleRes() = when (this) {
    PlaylistAction.PLAY_NEXT -> Res.string.play_next
    PlaylistAction.ADD_TO_QUEUE -> Res.string.add_to_queue
    PlaylistAction.EDIT_PLAYLIST -> Res.string.playlist_edit
    PlaylistAction.DELETE_PLAYLIST -> Res.string.playlist_delete
}

private fun PlaylistAction.iconRes(): DrawableResource = when (this) {
    PlaylistAction.PLAY_NEXT -> CoreUiRes.drawable.ic_play_next
    PlaylistAction.ADD_TO_QUEUE -> CoreUiRes.drawable.ic_add_to_queue
    PlaylistAction.EDIT_PLAYLIST -> CoreUiRes.drawable.ic_edit
    PlaylistAction.DELETE_PLAYLIST -> CoreUiRes.drawable.ic_delete
}
