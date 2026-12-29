package pw.vintr.music.nowplaying.player.presentation.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.HazeState
import pw.vintr.music.core.audio.player.domain.model.config.PlayerRepeatMode
import pw.vintr.music.core.audio.player.domain.model.config.PlayerShuffleMode
import pw.vintr.music.core.audio.player.domain.model.state.PlayerStateHolderModel
import pw.vintr.music.core.audio.player.domain.model.state.PlayerStatusModel
import pw.vintr.music.core.ui.kit.button.ButtonPlayerState
import pw.vintr.music.core.ui.kit.button.ButtonSimpleIcon
import pw.vintr.music.core.ui.kit.haze.hazeBlurBackground
import pw.vintr.music.core.ui.resources.Res
import pw.vintr.music.core.ui.resources.ic_repeat
import pw.vintr.music.core.ui.resources.ic_repeat_single
import pw.vintr.music.core.ui.resources.ic_shuffle
import pw.vintr.music.core.ui.resources.ic_skip_backward
import pw.vintr.music.core.ui.resources.ic_skip_forward
import pw.vintr.music.core.ui.theme.Bee0
import pw.vintr.music.core.ui.theme.VintrMusicExtendedTheme

@Composable
internal fun PlayerControls(
    playerState: PlayerStateHolderModel,
    shape: Shape = RoundedCornerShape(20.dp),
    onBackward: () -> Unit = {},
    onChangePlayerState: () -> Unit = {},
    onForward: () -> Unit = {},
    onSetNextRepeatMode: (PlayerRepeatMode) -> Unit = {},
    onSetNextShuffleMode: (PlayerShuffleMode) -> Unit = {},
    hazeState: HazeState? = null,
) {
    BoxWithConstraints(
        modifier = Modifier
            .padding(20.dp)
            .navigationBarsPadding()
            .fillMaxWidth()
            .clip(shape)
            .then(
                if (hazeState != null) {
                    Modifier.hazeBlurBackground(hazeState)
                } else {
                    Modifier
                },
            )
            .background(MaterialTheme.colorScheme.background.copy(alpha = 0.8f))
            .border(
                1.dp,
                VintrMusicExtendedTheme.colors.playerSliderStroke,
                shape,
            )
            .padding(vertical = 20.dp),
        contentAlignment = Alignment.Center,
    ) {
        val width = with(LocalDensity.current) {
            constraints.maxWidth
                .toDp()
                .coerceAtMost(340.dp)
        }

        Row(
            modifier = Modifier.width(width),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ButtonSimpleIcon(
                icon = when (playerState.repeatMode) {
                    PlayerRepeatMode.OFF,
                    PlayerRepeatMode.ON_SESSION -> Res.drawable.ic_repeat
                    PlayerRepeatMode.ON_SINGLE -> Res.drawable.ic_repeat_single
                },
                size = 40.dp,
                iconModifier = Modifier.size(28.dp),
                tint = when (playerState.repeatMode) {
                    PlayerRepeatMode.OFF -> VintrMusicExtendedTheme.colors.textRegular
                    PlayerRepeatMode.ON_SESSION,
                    PlayerRepeatMode.ON_SINGLE -> Bee0
                },
                onClick = { onSetNextRepeatMode(playerState.repeatMode) },
            )
            ButtonSimpleIcon(
                icon = Res.drawable.ic_skip_backward,
                size = 40.dp,
                iconModifier = Modifier.size(28.dp),
                onClick = { onBackward() },
            )
            ButtonPlayerState(
                isPlaying = playerState.status == PlayerStatusModel.PLAYING,
                isLoading = playerState.status == PlayerStatusModel.LOADING,
                onClick = { onChangePlayerState() },
            )
            ButtonSimpleIcon(
                icon = Res.drawable.ic_skip_forward,
                size = 40.dp,
                iconModifier = Modifier.size(28.dp),
                onClick = { onForward() },
            )
            ButtonSimpleIcon(
                icon = Res.drawable.ic_shuffle,
                size = 40.dp,
                iconModifier = Modifier.size(28.dp),
                tint = when (playerState.shuffleMode) {
                    PlayerShuffleMode.OFF -> VintrMusicExtendedTheme.colors.textRegular
                    PlayerShuffleMode.ON -> Bee0
                },
                onClick = { onSetNextShuffleMode(playerState.shuffleMode) },
            )
        }
    }
}
