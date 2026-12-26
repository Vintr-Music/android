package pw.vintr.music.core.ui.kit.toolbar

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import pw.vintr.music.core.ui.kit.dimen.DimensDp

@Immutable
data class ToolbarDimens(
    val height: Dp,
    val topPadding: Dp,
    val horizontalPadding: Dp,
    val buttonSize: Dp,
    val iconSize: Dp,
)

val REGULAR_TOOLBAR_HEIGHT = 56.dp

private val ToolbarButtonSize = 56.dp
private val ToolbarIconSize = 24.dp
private val ToolbarHorizontalPadding = 8.dp

val MobileToolbarDimens = ToolbarDimens(
    height = REGULAR_TOOLBAR_HEIGHT,
    topPadding = 0.dp,
    horizontalPadding = ToolbarHorizontalPadding,
    buttonSize = ToolbarButtonSize,
    iconSize = ToolbarIconSize,
)

private val DesktopHomeIconCenter =
    DimensDp.desktopOverlayMargin +
        DimensDp.desktopNavigationRailVerticalPadding +
        DimensDp.desktopNavigationRailItemSize / 2

val DesktopToolbarDimens = ToolbarDimens(
    height = REGULAR_TOOLBAR_HEIGHT,
    topPadding = DesktopHomeIconCenter - REGULAR_TOOLBAR_HEIGHT / 2,
    horizontalPadding = ToolbarHorizontalPadding,
    buttonSize = ToolbarButtonSize,
    iconSize = ToolbarIconSize,
)

val LocalToolbarDimens = staticCompositionLocalOf { MobileToolbarDimens }
