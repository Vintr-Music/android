package pw.vintr.music.core.ui.kit.scaffold

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import pw.vintr.music.core.ui.kit.button.DesktopRefreshButton
import pw.vintr.music.core.ui.kit.dimen.DimensDp
import pw.vintr.music.core.ui.kit.layout.PullRefreshLayout
import pw.vintr.music.core.ui.tools.compose.isDesktopPlatform

private class VintrScaffoldRefreshState {
    var owner: Any? = null
    var refreshing by mutableStateOf(false)
    var onRefresh by mutableStateOf<(() -> Unit)?>(null)
}

private val LocalVintrScaffoldRefresh = staticCompositionLocalOf<VintrScaffoldRefreshState?> { null }

/**
 * Registers pull-to-refresh for the nearest [VintrScaffold].
 * Use this when refresh belongs to nested content, such as a tab, while the button stays on the screen scaffold.
 */
@Composable
fun VintrScaffoldRefresh(
    refreshing: Boolean,
    onRefresh: () -> Unit,
) {
    val host = LocalVintrScaffoldRefresh.current
    val owner = remember { Any() }
    SideEffect {
        host?.owner = owner
        host?.refreshing = refreshing
        host?.onRefresh = onRefresh
    }
    DisposableEffect(host, owner) {
        onDispose {
            if (host?.owner === owner) {
                host.owner = null
                host.onRefresh = null
                host.refreshing = false
            }
        }
    }
}

@Composable
fun VintrScaffold(
    modifier: Modifier = Modifier,
    topBar: @Composable () -> Unit = {},
    containerColor: Color = MaterialTheme.colorScheme.background,
    refreshing: Boolean = false,
    onRefresh: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val childRefresh = remember { VintrScaffoldRefreshState() }
    val refreshAction = onRefresh ?: childRefresh.onRefresh
    val refreshInProgress = if (onRefresh != null) refreshing else childRefresh.refreshing

    CompositionLocalProvider(LocalVintrScaffoldRefresh provides childRefresh) {
        Surface(
            modifier = modifier,
            color = containerColor,
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Column(modifier = Modifier.fillMaxSize()) {
                    topBar()
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .navigationBarsPadding(),
                    ) {
                        if (refreshAction != null) {
                            PullRefreshLayout(
                                refreshing = refreshInProgress,
                                onRefresh = { refreshAction.invoke() },
                            ) {
                                content()
                            }
                        } else {
                            content()
                        }
                    }
                }

                if (isDesktopPlatform && refreshAction != null) {
                    DesktopRefreshButton(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(
                                top = DimensDp.desktopOverlayMargin +
                                    DimensDp.desktopNavigationRailVerticalPadding,
                                end = DimensDp.desktopOverlayMargin,
                            ),
                        refreshing = refreshInProgress,
                        onClick = { refreshAction.invoke() },
                    )
                }
            }
        }
    }
}
