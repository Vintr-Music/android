package pw.vintr.music.albumactionsheet.presentation.ui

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
import coil3.request.ImageRequest
import coil3.request.crossfade
import coil3.size.Size
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import pw.vintr.music.albumactionsheet.domain.model.AlbumAction
import pw.vintr.music.albumactionsheet.presentation.entity.AlbumActionSheetInfo
import pw.vintr.music.albumactionsheet.presentation.entity.iconRes
import pw.vintr.music.albumactionsheet.presentation.entity.titleRes
import pw.vintr.music.albumactionsheet.presentation.viewmodel.AlbumActionViewModel
import pw.vintr.music.core.ui.kit.common.ActionSheetInfoParam
import pw.vintr.music.core.ui.kit.menu.MenuItem
import pw.vintr.music.core.ui.kit.modifier.artworkContainer
import pw.vintr.music.core.ui.kit.modifier.dialogContainer
import pw.vintr.music.core.ui.theme.RubikMedium16
import pw.vintr.music.core.ui.theme.RubikRegular14
import pw.vintr.music.core.ui.theme.VintrMusicExtendedTheme
import pw.vintr.music.core.ui.tools.compose.ColumnItems
import pw.vintr.music.core.ui.tools.format.DurationFormat
import pw.vintr.music.feature.action.sheet.album.impl.resources.Res
import pw.vintr.music.feature.action.sheet.album.impl.resources.playing_time
import pw.vintr.music.feature.action.sheet.album.impl.resources.tracks_count

@Composable
internal fun AlbumActionSheet(
    actionSheetInfo: AlbumActionSheetInfo,
    allowedActions: List<AlbumAction> = listOf(
        AlbumAction.PLAY_NEXT,
        AlbumAction.ADD_TO_QUEUE,
    ),
    viewModel: AlbumActionViewModel = koinViewModel(),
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
                        .data(actionSheetInfo.album.artworkUrl)
                        .size(Size(constraints.maxWidth, constraints.maxHeight))
                        .crossfade(enable = true)
                        .build(),
                    contentScale = ContentScale.Crop,
                    contentDescription = null,
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = actionSheetInfo.album.name,
                    style = RubikMedium16,
                    color = VintrMusicExtendedTheme.colors.textRegular,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = actionSheetInfo.album.artistAndYear,
                    style = RubikRegular14,
                    color = VintrMusicExtendedTheme.colors.textSecondary,
                )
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
                            AlbumAction.PLAY_NEXT -> viewModel.playNext()
                            AlbumAction.ADD_TO_QUEUE -> viewModel.addToQueue()
                        }
                    }
                    .padding(vertical = 8.dp),
                title = stringResource(action.titleRes),
                titleStyle = RubikMedium16,
                leading = {
                    Icon(
                        modifier = Modifier.size(20.dp),
                        painter = painterResource(action.iconRes),
                        tint = VintrMusicExtendedTheme.colors.textRegular,
                        contentDescription = null,
                    )
                },
            )
        }
    }
}
