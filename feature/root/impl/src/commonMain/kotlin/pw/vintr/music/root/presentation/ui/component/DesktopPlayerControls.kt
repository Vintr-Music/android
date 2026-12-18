package pw.vintr.music.root.presentation.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.painterResource
import pw.vintr.music.core.audio.player.domain.model.config.PlayerRepeatMode
import pw.vintr.music.core.audio.player.domain.model.config.PlayerShuffleMode
import pw.vintr.music.core.audio.player.domain.model.state.PlayerStateHolderModel
import pw.vintr.music.core.audio.player.domain.model.state.PlayerStatusModel
import pw.vintr.music.core.ui.kit.button.ButtonPlayerState
import pw.vintr.music.core.ui.kit.button.ButtonSimpleIcon
import pw.vintr.music.core.ui.resources.Res
import pw.vintr.music.core.ui.resources.ic_play
import pw.vintr.music.core.ui.resources.ic_repeat
import pw.vintr.music.core.ui.resources.ic_repeat_single
import pw.vintr.music.core.ui.resources.ic_shuffle
import pw.vintr.music.core.ui.resources.ic_skip_backward
import pw.vintr.music.core.ui.resources.ic_skip_forward
import pw.vintr.music.core.ui.theme.Bee0
import pw.vintr.music.core.ui.theme.Black0
import pw.vintr.music.core.ui.theme.VintrMusicExtendedTheme

private val InactivePlayButtonBackground = Color(0xFFEBEBF5)

@Composable
internal fun DesktopPlayerControls(
    modifier: Modifier = Modifier,
    playerState: PlayerStateHolderModel,
    enabled: Boolean,
    onBackward: () -> Unit,
    onChangePlayerState: () -> Unit,
    onForward: () -> Unit,
    onSetNextRepeatMode: (PlayerRepeatMode) -> Unit,
    onSetNextShuffleMode: (PlayerShuffleMode) -> Unit,
) {
    Row(
        modifier = modifier.width(232.dp),
        horizontalArrangement = Arrangement.spacedBy(22.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ButtonSimpleIcon(
            icon = when (playerState.repeatMode) {
                PlayerRepeatMode.OFF,
                PlayerRepeatMode.ON_SESSION -> Res.drawable.ic_repeat
                PlayerRepeatMode.ON_SINGLE -> Res.drawable.ic_repeat_single
            },
            size = 24.dp,
            iconModifier = Modifier.size(24.dp),
            tint = when {
                !enabled -> VintrMusicExtendedTheme.colors.textSecondary
                playerState.repeatMode == PlayerRepeatMode.OFF -> {
                    VintrMusicExtendedTheme.colors.textRegular
                }
                else -> Bee0
            },
            onClick = {
                if (enabled) onSetNextRepeatMode(playerState.repeatMode)
            },
        )
        ButtonSimpleIcon(
            icon = Res.drawable.ic_skip_backward,
            size = 24.dp,
            iconModifier = Modifier.size(24.dp),
            tint = if (enabled) {
                VintrMusicExtendedTheme.colors.textRegular
            } else {
                VintrMusicExtendedTheme.colors.textSecondary
            },
            onClick = { if (enabled) onBackward() },
        )
        if (enabled) {
            ButtonPlayerState(
                size = 48.dp,
                isPlaying = playerState.status == PlayerStatusModel.PLAYING,
                isLoading = playerState.status == PlayerStatusModel.LOADING,
                onClick = onChangePlayerState,
            )
        } else {
            DesktopInactivePlayButton()
        }
        ButtonSimpleIcon(
            icon = Res.drawable.ic_skip_forward,
            size = 24.dp,
            iconModifier = Modifier.size(24.dp),
            tint = if (enabled) {
                VintrMusicExtendedTheme.colors.textRegular
            } else {
                VintrMusicExtendedTheme.colors.textSecondary
            },
            onClick = { if (enabled) onForward() },
        )
        ButtonSimpleIcon(
            icon = Res.drawable.ic_shuffle,
            size = 24.dp,
            iconModifier = Modifier.size(24.dp),
            tint = when {
                !enabled -> VintrMusicExtendedTheme.colors.textSecondary
                playerState.shuffleMode == PlayerShuffleMode.ON -> Bee0
                else -> VintrMusicExtendedTheme.colors.textRegular
            },
            onClick = {
                if (enabled) onSetNextShuffleMode(playerState.shuffleMode)
            },
        )
    }
}

@Composable
private fun DesktopInactivePlayButton() {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(InactivePlayButtonBackground)
            .clickable(enabled = false, onClick = {}),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(Res.drawable.ic_play),
            contentDescription = null,
            tint = Black0,
        )
    }
}
