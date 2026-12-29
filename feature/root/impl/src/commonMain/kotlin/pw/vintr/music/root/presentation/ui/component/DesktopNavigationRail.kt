package pw.vintr.music.root.presentation.ui.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import dev.chrisbanes.haze.HazeState
import pw.vintr.music.core.ui.kit.dimen.DimensDp
import pw.vintr.music.core.ui.kit.haze.hazeBlurBackground
import pw.vintr.music.core.ui.theme.Gray1
import pw.vintr.music.core.ui.theme.VintrMusicExtendedTheme

private val RailShape = RoundedCornerShape(10.dp)

@Composable
internal fun DesktopNavigationRail(
    hazeState: HazeState,
    modifier: Modifier = Modifier,
    items: List<DesktopNavigationRailItem>,
) {
    Column(
        modifier = modifier
            .clip(RailShape)
            .hazeBlurBackground(hazeState)
            .background(Color.Black.copy(alpha = 0.8f))
            .border(
                BorderStroke(1.dp, Gray1),
                RailShape,
            )
            .padding(vertical = DimensDp.desktopNavigationRailVerticalPadding),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        items.forEach { item ->
            DesktopNavigationRailTab(
                selected = item.selected,
                icon = item.icon,
                onClick = item.onClick,
            )
        }
    }
}

internal data class DesktopNavigationRailItem(
    val selected: Boolean,
    val icon: DrawableResource,
    val onClick: () -> Unit,
)

@Composable
private fun DesktopNavigationRailTab(
    selected: Boolean,
    icon: DrawableResource,
    onClick: () -> Unit,
) {
    val tint = if (selected) {
        VintrMusicExtendedTheme.colors.navBarSelected
    } else {
        VintrMusicExtendedTheme.colors.navBarUnselected
    }

    Box(
        modifier = Modifier
            .size(DimensDp.desktopNavigationRailItemSize)
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            modifier = Modifier.size(24.dp),
            painter = painterResource(icon),
            contentDescription = null,
            tint = tint,
        )
    }
}
