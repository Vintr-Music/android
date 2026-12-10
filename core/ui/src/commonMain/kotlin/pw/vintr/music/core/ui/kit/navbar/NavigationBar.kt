package pw.vintr.music.core.ui.kit.navbar

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BottomAppBarDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import pw.vintr.music.core.ui.kit.dimen.DimensDp
import pw.vintr.music.core.ui.kit.resource.drawablePainter
import pw.vintr.music.core.ui.theme.VintrMusicExtendedTheme

@Composable
fun AppNavigationBar(
    modifier: Modifier = Modifier,
    windowInsets: WindowInsets = BottomAppBarDefaults.windowInsets,
    content: @Composable RowScope.() -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.background,
        shape = RectangleShape,
        modifier = modifier,
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .windowInsetsPadding(windowInsets)
                .padding(horizontal = 24.dp)
                .height(DimensDp.bottomNavigationHeight),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            content = content
        )
    }
}

@Composable
fun AppNavBarItem(
    modifier: Modifier = Modifier,
    selected: Boolean,
    onClick: () -> Unit,
    icon: Int,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    selectedContentColor: Color = VintrMusicExtendedTheme.colors.navBarSelected,
    unselectedContentColor: Color = VintrMusicExtendedTheme.colors.navBarUnselected,
) {
    AppNavBarItem(
        modifier = modifier,
        selected = selected,
        onClick = onClick,
        painter = drawablePainter(icon),
        interactionSource = interactionSource,
        selectedContentColor = selectedContentColor,
        unselectedContentColor = unselectedContentColor,
    )
}

@Composable
fun AppNavBarItem(
    modifier: Modifier = Modifier,
    selected: Boolean,
    onClick: () -> Unit,
    icon: DrawableResource,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    selectedContentColor: Color = VintrMusicExtendedTheme.colors.navBarSelected,
    unselectedContentColor: Color = VintrMusicExtendedTheme.colors.navBarUnselected,
) {
    AppNavBarItem(
        modifier = modifier,
        selected = selected,
        onClick = onClick,
        painter = painterResource(icon),
        interactionSource = interactionSource,
        selectedContentColor = selectedContentColor,
        unselectedContentColor = unselectedContentColor,
    )
}

@Composable
fun AppNavBarItem(
    modifier: Modifier = Modifier,
    selected: Boolean,
    onClick: () -> Unit,
    painter: Painter,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    selectedContentColor: Color = VintrMusicExtendedTheme.colors.navBarSelected,
    unselectedContentColor: Color = VintrMusicExtendedTheme.colors.navBarUnselected,
) {
    val ripple = ripple(bounded = true, color = selectedContentColor)

    Box(
        modifier
            .clip(RoundedCornerShape(8.dp))
            .selectable(
                selected = selected,
                onClick = onClick,
                role = Role.Tab,
                interactionSource = interactionSource,
                indication = ripple
            )
            .fillMaxHeight()
            .padding(horizontal = 16.dp)
            .width(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier.size(24.dp),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painter,
                contentDescription = null,
                tint = if (selected) selectedContentColor else unselectedContentColor,
            )
        }
    }
}
