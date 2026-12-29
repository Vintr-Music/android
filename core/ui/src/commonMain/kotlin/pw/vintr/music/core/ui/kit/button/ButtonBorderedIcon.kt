package pw.vintr.music.core.ui.kit.button

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.HazeState
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import pw.vintr.music.core.ui.kit.haze.hazeBlurBackground
import pw.vintr.music.core.ui.kit.resource.drawablePainter
import pw.vintr.music.core.ui.theme.VintrMusicExtendedTheme

@Composable
fun ButtonBorderedIcon(
    modifier: Modifier = Modifier,
    iconModifier: Modifier = Modifier,
    iconRes: Int,
    onClick: () -> Unit,
    size: Dp = 32.dp,
    tint: Color = VintrMusicExtendedTheme.colors.textRegular,
    hazeState: HazeState? = null,
) {
    ButtonBorderedIcon(
        modifier = modifier,
        iconModifier = iconModifier,
        painter = drawablePainter(iconRes),
        onClick = onClick,
        size = size,
        tint = tint,
        hazeState = hazeState,
    )
}

@Composable
fun ButtonBorderedIcon(
    modifier: Modifier = Modifier,
    iconModifier: Modifier = Modifier,
    icon: DrawableResource,
    onClick: () -> Unit,
    size: Dp = 32.dp,
    tint: Color = VintrMusicExtendedTheme.colors.textRegular,
    hazeState: HazeState? = null,
) {
    ButtonBorderedIcon(
        modifier = modifier,
        iconModifier = iconModifier,
        painter = painterResource(icon),
        onClick = onClick,
        size = size,
        tint = tint,
        hazeState = hazeState,
    )
}

@Composable
fun ButtonBorderedIcon(
    modifier: Modifier = Modifier,
    iconModifier: Modifier = Modifier,
    painter: Painter,
    onClick: () -> Unit,
    size: Dp = 32.dp,
    tint: Color = VintrMusicExtendedTheme.colors.textRegular,
    hazeState: HazeState? = null,
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(10.dp))
            .then(
                if (hazeState != null) {
                    Modifier.hazeBlurBackground(hazeState)
                } else {
                    Modifier
                },
            )
            .background(
                VintrMusicExtendedTheme.colors.borderedIconButtonBackground,
                shape = RoundedCornerShape(10.dp)
            )
            .border(
                BorderStroke(
                    1.dp,
                    VintrMusicExtendedTheme.colors.borderedIconButtonStroke
                ),
                shape = RoundedCornerShape(10.dp)
            )
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            modifier = iconModifier,
            painter = painter,
            contentDescription = "Simple icon button",
            tint = tint
        )
    }
}
