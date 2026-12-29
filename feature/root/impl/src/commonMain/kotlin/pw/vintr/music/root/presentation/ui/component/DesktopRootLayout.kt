package pw.vintr.music.root.presentation.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import pw.vintr.music.core.ui.kit.dimen.ContentInsets
import pw.vintr.music.core.ui.kit.dimen.DimensDp
import pw.vintr.music.core.ui.kit.dimen.LocalContentInsets
import pw.vintr.music.core.ui.tools.extension.noRippleClickable

@Composable
internal fun DesktopRootLayout(
    modifier: Modifier = Modifier,
    navigationRail: @Composable (HazeState) -> Unit,
    nowPlayingBar: @Composable (HazeState) -> Unit,
    content: @Composable () -> Unit,
) {
    val density = LocalDensity.current
    val overlayMargin = DimensDp.desktopOverlayMargin
    val scrimHeight = DimensDp.desktopNowPlayingScrimHeight

    var railOccupiedStart by remember { mutableStateOf(0.dp) }
    var barOccupiedBottom by remember { mutableStateOf(scrimHeight) }
    val hazeState = rememberHazeState()

    Box(modifier = modifier.fillMaxSize()) {
        CompositionLocalProvider(
            LocalContentInsets provides ContentInsets(
                start = railOccupiedStart,
                // Mirror left rail inset on the right for visual balance
                end = railOccupiedStart,
                bottom = barOccupiedBottom,
            ),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .hazeSource(hazeState)
                    .background(MaterialTheme.colorScheme.background),
            ) {
                content()

                // Gradient scrim under the Now Playing bar
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(scrimHeight)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.Black,
                                ),
                            ),
                        )
                        .noRippleClickable(),
                )
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(overlayMargin)
                .onSizeChanged { size ->
                    railOccupiedStart = with(density) {
                        size.width.toDp() + overlayMargin
                    }
                }
                .noRippleClickable(),
        ) {
            navigationRail(hazeState)
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(overlayMargin)
                .onSizeChanged { size ->
                    val measuredBottom = with(density) {
                        size.height.toDp() + overlayMargin
                    }
                    barOccupiedBottom = maxOf(measuredBottom, scrimHeight)
                },
        ) {
            nowPlayingBar(hazeState)
        }
    }
}
