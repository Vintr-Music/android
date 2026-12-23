package pw.vintr.music.core.ui.kit.dimen

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

data class ContentInsets(
    val start: Dp = 0.dp,
    val top: Dp = 0.dp,
    val end: Dp = 0.dp,
    val bottom: Dp = 0.dp,
)

/**
 * Overlay chrome insets for the current composition.
 * Provided only around content that sits under overlay chrome.
 * Root stack screens and root sheets receive the default zero insets.
 */
val LocalContentInsets = compositionLocalOf { ContentInsets() }

fun ContentInsets.asPaddingValues(
    base: Dp = 0.dp,
    top: Dp = base,
    bottom: Dp = base,
    start: Dp = base,
    end: Dp = base,
): PaddingValues = PaddingValues(
    start = start + this.start,
    top = top + this.top,
    end = end + this.end,
    bottom = bottom + this.bottom,
)
