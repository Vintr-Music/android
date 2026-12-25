package pw.vintr.music.core.ui.kit.button

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import pw.vintr.music.core.ui.kit.dimen.DimensDp
import pw.vintr.music.core.ui.resources.Res
import pw.vintr.music.core.ui.resources.common_refresh
import pw.vintr.music.core.ui.resources.ic_refresh
import pw.vintr.music.core.ui.theme.Bee1
import pw.vintr.music.core.ui.theme.VintrMusicExtendedTheme

private val RefreshButtonShape = RoundedCornerShape(10.dp)

@Composable
fun DesktopRefreshButton(
    refreshing: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(DimensDp.desktopNavigationRailItemSize)
            .clip(RefreshButtonShape)
            .background(
                VintrMusicExtendedTheme.colors.borderedIconButtonBackground,
                shape = RefreshButtonShape,
            )
            .border(
                BorderStroke(1.dp, VintrMusicExtendedTheme.colors.borderedIconButtonStroke),
                shape = RefreshButtonShape,
            )
            .clickable(enabled = !refreshing, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        if (refreshing) {
            CircularProgressIndicator(
                modifier = Modifier.size(24.dp),
                color = Bee1,
                strokeWidth = 2.dp,
            )
        } else {
            Icon(
                modifier = Modifier.size(24.dp),
                painter = painterResource(Res.drawable.ic_refresh),
                contentDescription = stringResource(Res.string.common_refresh),
                tint = VintrMusicExtendedTheme.colors.textRegular,
            )
        }
    }
}
