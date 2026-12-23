package pw.vintr.music.core.ui.kit.toolbar.collapsing

import androidx.compose.ui.awt.awtEventOrNull
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerEvent
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import java.awt.event.MouseWheelEvent
import kotlin.math.abs
import kotlin.math.sqrt

internal actual fun PointerEvent.calculateCollapsingMouseWheelScroll(
    bounds: IntSize,
    density: Density,
): Offset {
    val scrollAmount = (awtEventOrNull as? MouseWheelEvent)?.scrollAmount?.toFloat() ?: 1f
    val scrollDelta = changes.fold(Offset.Zero) { acc, change -> acc + change.scrollDelta }
    val byPage = (awtEventOrNull as? MouseWheelEvent)?.scrollType == MouseWheelEvent.WHEEL_BLOCK_SCROLL

    val raw = if (byPage) {
        Offset(
            x = scrollDelta.x * bounds.width,
            y = scrollDelta.y * bounds.height,
        )
    } else {
        when (desktopOs()) {
            DesktopOs.Linux -> Offset(
                x = scrollDelta.x * sqrt(bounds.width.toFloat()),
                y = scrollDelta.y * sqrt(bounds.height.toFloat()),
            )
            DesktopOs.MacOS -> with(density) { scrollDelta * 10.dp.toPx() }
            DesktopOs.Windows, DesktopOs.Unknown -> Offset(
                x = scrollDelta.x * (bounds.width / 20f),
                y = scrollDelta.y * (bounds.height / 20f),
            )
        }
    }

    return raw * -scrollAmount
}

internal actual fun PointerEvent.isPreciseCollapsingWheelScroll(): Boolean {
    val event = awtEventOrNull as? MouseWheelEvent ?: return false
    return when (desktopOs()) {
        // Compose treats every Windows wheel as non-precise so free-spin still animates.
        DesktopOs.Windows -> false
        else -> abs(event.preciseWheelRotation - event.wheelRotation.toDouble()) > 0.001
    }
}

internal actual val isCollapsingSmoothScrollingEnabled: Boolean
    get() = System.getProperty("compose.scrolling.smooth.enabled") != "false"

private enum class DesktopOs { Linux, Windows, MacOS, Unknown }

private fun desktopOs(): DesktopOs {
    val name = System.getProperty("os.name")
    return when {
        name?.startsWith("Linux") == true -> DesktopOs.Linux
        name?.startsWith("Win") == true -> DesktopOs.Windows
        name == "Mac OS X" -> DesktopOs.MacOS
        else -> DesktopOs.Unknown
    }
}
