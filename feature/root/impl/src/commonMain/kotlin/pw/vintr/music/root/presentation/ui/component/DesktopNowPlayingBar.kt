package pw.vintr.music.root.presentation.ui.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import pw.vintr.music.core.audio.player.domain.model.config.PlayerRepeatMode
import pw.vintr.music.core.audio.player.domain.model.config.PlayerShuffleMode
import pw.vintr.music.core.audio.player.domain.model.state.PlayerProgressModel
import pw.vintr.music.core.audio.player.domain.model.state.PlayerStateHolderModel
import dev.chrisbanes.haze.HazeState
import pw.vintr.music.core.ui.kit.button.ButtonBorderedIcon
import pw.vintr.music.core.ui.kit.haze.hazeBlurBackground
import pw.vintr.music.core.ui.kit.dimen.DimensDp
import pw.vintr.music.core.ui.kit.image.ArtworkAsyncImage
import pw.vintr.music.core.ui.kit.image.playlistNoArtworkPainter
import pw.vintr.music.core.ui.kit.player.DesktopPlayerProgressBar
import pw.vintr.music.core.ui.kit.player.DesktopVolumeControl
import pw.vintr.music.core.ui.resources.Res
import pw.vintr.music.core.ui.resources.ic_equalizer
import pw.vintr.music.core.ui.resources.ic_more_horizontal
import pw.vintr.music.core.ui.resources.ic_track_queue
import pw.vintr.music.core.ui.theme.Gray1
import pw.vintr.music.core.ui.theme.RubikMedium16
import pw.vintr.music.core.ui.theme.RubikRegular14
import pw.vintr.music.core.ui.theme.VintrMusicExtendedTheme
import pw.vintr.music.core.ui.tools.extension.noRippleClickable

private val BarShape = RoundedCornerShape(10.dp)
private val ArtworkShape = RoundedCornerShape(4.dp)
private val SideBlockMinWidth = DimensDp.desktopNowPlayingBarSideWidth
private val BlockSpacing = 18.dp

@Composable
internal fun DesktopNowPlayingBar(
    hazeState: HazeState,
    modifier: Modifier = Modifier,
    playerState: PlayerStateHolderModel,
    progress: PlayerProgressModel,
    volume: Float,
    onVolumeChange: (Float) -> Unit,
    onSeek: (Float) -> Unit,
    onSeekEnd: () -> Unit,
    onBackward: () -> Unit,
    onChangePlayerState: () -> Unit,
    onForward: () -> Unit,
    onSetNextRepeatMode: (PlayerRepeatMode) -> Unit,
    onSetNextShuffleMode: (PlayerShuffleMode) -> Unit,
    onManageSessionClick: () -> Unit,
    onTrackActionClick: () -> Unit,
    onArtworkClick: () -> Unit,
    onEqualizerClick: () -> Unit,
) {
    val currentTrack = playerState.currentTrack
    val hasTrack = currentTrack != null

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(BarShape)
            .hazeBlurBackground(hazeState)
            .background(MaterialTheme.colorScheme.background.copy(alpha = 0.8f))
            .border(
                BorderStroke(1.dp, Gray1),
                BarShape,
            )
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(BlockSpacing),
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .widthIn(min = SideBlockMinWidth),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top,
        ) {
            DesktopNowPlayingArtwork(
                artworkUrl = currentTrack?.artworkUrl,
                enabled = hasTrack,
                onClick = onArtworkClick,
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Column {
                    Text(
                        text = currentTrack?.metadata?.title.orEmpty(),
                        style = RubikMedium16,
                        color = VintrMusicExtendedTheme.colors.textRegular,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = currentTrack?.metadata?.artist.orEmpty(),
                        style = RubikRegular14,
                        color = VintrMusicExtendedTheme.colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    ButtonBorderedIcon(
                        icon = Res.drawable.ic_track_queue,
                        iconModifier = Modifier.size(16.dp),
                        onClick = { if (hasTrack) onManageSessionClick() },
                    )
                    ButtonBorderedIcon(
                        icon = Res.drawable.ic_more_horizontal,
                        iconModifier = Modifier.size(16.dp),
                        onClick = { if (hasTrack) onTrackActionClick() },
                    )
                }
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            DesktopPlayerProgressBar(
                progress = progress.progress,
                trackDuration = progress.duration,
                enabled = hasTrack,
                onSeek = onSeek,
                onSeekEnd = onSeekEnd,
            )
            DesktopPlayerControls(
                playerState = playerState,
                enabled = hasTrack,
                onBackward = onBackward,
                onChangePlayerState = onChangePlayerState,
                onForward = onForward,
                onSetNextRepeatMode = onSetNextRepeatMode,
                onSetNextShuffleMode = onSetNextShuffleMode,
            )
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .widthIn(min = SideBlockMinWidth)
                .height(DimensDp.desktopNowPlayingArtworkSize),
            contentAlignment = Alignment.CenterEnd,
        ) {
            Column(
                modifier = Modifier.width(145.dp).fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
                horizontalAlignment = Alignment.End,
            ) {
                DesktopVolumeControl(
                    volume = volume,
                    onVolumeChange = onVolumeChange,
                )
                ButtonBorderedIcon(
                    icon = Res.drawable.ic_equalizer,
                    iconModifier = Modifier.size(16.dp),
                    onClick = onEqualizerClick,
                )
            }
        }
    }
}

@Composable
private fun DesktopNowPlayingArtwork(
    artworkUrl: String?,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()

    Box(
        modifier = Modifier
            .size(DimensDp.desktopNowPlayingArtworkSize)
            .clip(ArtworkShape)
            .background(VintrMusicExtendedTheme.colors.coverBackground)
            .hoverable(interactionSource = interactionSource, enabled = enabled)
            .then(
                if (enabled) {
                    Modifier.noRippleClickable(onClick = onClick)
                } else {
                    Modifier
                },
            ),
    ) {
        ArtworkAsyncImage(
            modifier = Modifier.fillMaxSize(),
            url = artworkUrl,
            error = playlistNoArtworkPainter(),
        )
        if (enabled && isHovered) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White.copy(alpha = 0.16f)),
            )
        }
    }
}
