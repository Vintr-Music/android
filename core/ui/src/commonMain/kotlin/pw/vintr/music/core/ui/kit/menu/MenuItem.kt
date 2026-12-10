package pw.vintr.music.core.ui.kit.menu

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.size
import androidx.compose.material.Icon
import androidx.compose.material3.Switch
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import pw.vintr.music.core.ui.kit.resource.drawablePainter
import pw.vintr.music.core.ui.theme.Bee0
import pw.vintr.music.core.ui.theme.switchColors

@Composable
fun MenuItem(
    modifier: Modifier = Modifier,
    title: String,
    subtitle: String? = null,
    titleStyle: TextStyle? = null,
    leading: @Composable (RowScope.() -> Unit)? = null,
    trailing: @Composable (RowScope.() -> Unit)? = null,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        leading?.invoke(this)
        MenuTitle(
            modifier = Modifier.weight(1f),
            title = title,
            subtitle = subtitle,
            titleStyle = titleStyle,
        )
        trailing?.invoke(this)
    }
}

@Composable
fun MenuItemIconified(
    modifier: Modifier = Modifier,
    title: String,
    subtitle: String? = null,
    titleStyle: TextStyle? = null,
    iconTint: Color = Bee0,
    iconSize: Dp = 24.dp,
    iconRes: Int,
    trailing: @Composable (RowScope.() -> Unit)? = null,
) {
    MenuItemIconified(
        modifier = modifier,
        title = title,
        subtitle = subtitle,
        titleStyle = titleStyle,
        iconTint = iconTint,
        iconSize = iconSize,
        painter = drawablePainter(iconRes),
        trailing = trailing,
    )
}

@Composable
fun MenuItemIconified(
    modifier: Modifier = Modifier,
    title: String,
    subtitle: String? = null,
    titleStyle: TextStyle? = null,
    iconTint: Color = Bee0,
    iconSize: Dp = 24.dp,
    icon: DrawableResource,
    trailing: @Composable (RowScope.() -> Unit)? = null,
) {
    MenuItemIconified(
        modifier = modifier,
        title = title,
        subtitle = subtitle,
        titleStyle = titleStyle,
        iconTint = iconTint,
        iconSize = iconSize,
        painter = painterResource(icon),
        trailing = trailing,
    )
}

@Composable
fun MenuItemIconified(
    modifier: Modifier = Modifier,
    title: String,
    subtitle: String? = null,
    titleStyle: TextStyle? = null,
    iconTint: Color = Bee0,
    iconSize: Dp = 24.dp,
    painter: Painter,
    trailing: @Composable (RowScope.() -> Unit)? = null,
) {
    MenuItem(
        modifier = modifier,
        title = title,
        subtitle = subtitle,
        titleStyle = titleStyle,
        leading = {
            Icon(
                modifier = Modifier.size(iconSize),
                painter = painter,
                tint = iconTint,
                contentDescription = null
            )
        },
        trailing = trailing,
    )
}

@Composable
fun MenuItemSwitchable(
    modifier: Modifier = Modifier,
    title: String,
    subtitle: String? = null,
    checked: Boolean = false,
    onCheckedChange: (Boolean) -> Unit
) {
    MenuItem(
        modifier = modifier,
        title = title,
        subtitle = subtitle,
        trailing = {
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = switchColors())
        },
    )
}
