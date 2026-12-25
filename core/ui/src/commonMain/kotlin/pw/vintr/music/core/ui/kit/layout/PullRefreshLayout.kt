package pw.vintr.music.core.ui.kit.layout

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import pw.vintr.music.core.ui.theme.Bee1
import pw.vintr.music.core.ui.tools.compose.isDesktopPlatform

@Composable
fun PullRefreshLayout(
    modifier: Modifier = Modifier,
    refreshing: Boolean = false,
    enabled: Boolean = true,
    onRefresh: () -> Unit,
    content: @Composable () -> Unit,
) {
    if (!enabled) {
        content()
        return
    }

    val state = rememberPullToRefreshState()

    PullToRefreshBox(
        isRefreshing = refreshing,
        onRefresh = onRefresh,
        modifier = modifier.fillMaxSize(),
        state = state,
        indicator = {
            if (!isDesktopPlatform) {
                PullToRefreshDefaults.Indicator(
                    modifier = Modifier.align(Alignment.TopCenter),
                    isRefreshing = refreshing,
                    state = state,
                    color = Bee1,
                )
            }
        },
    ) {
        content()
    }
}
