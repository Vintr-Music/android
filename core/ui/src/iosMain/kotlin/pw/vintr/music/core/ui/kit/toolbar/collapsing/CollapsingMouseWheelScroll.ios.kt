package pw.vintr.music.core.ui.kit.toolbar.collapsing

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerEvent
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp

internal actual fun PointerEvent.calculateCollapsingMouseWheelScroll(
    bounds: IntSize,
    density: Density,
): Offset {
    val scrollDelta = changes.fold(Offset.Zero) { acc, change -> acc + change.scrollDelta }
    val step = with(density) { 64.dp.toPx() }
    return Offset(x = scrollDelta.x * step, y = scrollDelta.y * step) * -1f
}

internal actual fun PointerEvent.isPreciseCollapsingWheelScroll(): Boolean = false

internal actual val isCollapsingSmoothScrollingEnabled: Boolean = true
