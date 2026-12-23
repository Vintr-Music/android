package pw.vintr.music.core.ui.kit.toolbar.collapsing

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerEvent
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntSize

internal expect fun PointerEvent.calculateCollapsingMouseWheelScroll(
    bounds: IntSize,
    density: Density,
): Offset

internal expect fun PointerEvent.isPreciseCollapsingWheelScroll(): Boolean

internal expect val isCollapsingSmoothScrollingEnabled: Boolean
