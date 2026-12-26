package pw.vintr.music.core.ui.kit.toolbar

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import pw.vintr.music.core.ui.theme.VintrMusicExtendedTheme

@Composable
fun ToolbarIconButton(
    icon: DrawableResource,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = VintrMusicExtendedTheme.colors.textRegular,
    contentDescription: String? = null,
) {
    val toolbarDimens = LocalToolbarDimens.current

    Box(
        modifier = modifier
            .size(toolbarDimens.buttonSize)
            .clip(CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            modifier = Modifier.size(toolbarDimens.iconSize),
            painter = painterResource(icon),
            contentDescription = contentDescription,
            tint = tint,
        )
    }
}
