package pw.vintr.music.core.ui.kit.player

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SliderState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import pw.vintr.music.core.ui.theme.Bee0
import pw.vintr.music.core.ui.theme.Gilroy12
import pw.vintr.music.core.ui.theme.Gray4
import pw.vintr.music.core.ui.theme.VintrMusicExtendedTheme
import pw.vintr.music.core.ui.tools.format.DurationFormat

private val ProgressTrackMinWidth = 200.dp
private val ProgressTrackHeight = 4.dp
private val ProgressThumbRadius = 7.dp
private val TimeLabelWidth = 44.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DesktopPlayerProgressBar(
    modifier: Modifier = Modifier,
    progress: Float = 0f,
    trackDuration: Float = 0f,
    enabled: Boolean = true,
    onSeek: (Float) -> Unit = {},
    onSeekEnd: () -> Unit = {},
) {
    val safeDuration = trackDuration.coerceAtLeast(0f)
    val safeProgress = progress.coerceIn(0f, safeDuration.takeIf { it > 0f } ?: 0f)
    val sliderInteractive = enabled && safeDuration > 0f

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .width(TimeLabelWidth)
                .padding(horizontal = 5.dp),
            contentAlignment = Alignment.CenterEnd,
        ) {
            Text(
                text = if (enabled) {
                    DurationFormat.formatMillis(safeProgress.toLong())
                } else {
                    ""
                },
                style = Gilroy12,
                color = VintrMusicExtendedTheme.colors.textRegular,
                textAlign = TextAlign.End,
                maxLines = 1,
            )
        }
        Slider(
            modifier = Modifier
                .widthIn(min = ProgressTrackMinWidth)
                .width(ProgressTrackMinWidth)
                .height(20.dp),
            value = safeProgress,
            onValueChange = { if (sliderInteractive) onSeek(it) },
            onValueChangeFinished = { if (sliderInteractive) onSeekEnd() },
            enabled = sliderInteractive,
            valueRange = 0f..(safeDuration.takeIf { it > 0f } ?: 1f),
            colors = SliderDefaults.colors(
                thumbColor = Color.Transparent,
                disabledThumbColor = Color.Transparent,
                activeTrackColor = Color.Transparent,
                inactiveTrackColor = Color.Transparent,
                disabledActiveTrackColor = Color.Transparent,
                disabledInactiveTrackColor = Color.Transparent,
            ),
            track = { sliderState ->
                DesktopProgressTrack(sliderState = sliderState)
            },
            thumb = {
                if (enabled) {
                    Canvas(modifier = Modifier.size(ProgressThumbRadius * 2)) {
                        drawCircle(
                            color = if (sliderInteractive) Bee0 else Gray4,
                        )
                    }
                }
            },
        )
        Box(
            modifier = Modifier
                .width(TimeLabelWidth)
                .padding(horizontal = 5.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            Text(
                text = if (enabled) {
                    DurationFormat.formatMillis(safeDuration.toLong())
                } else {
                    ""
                },
                style = Gilroy12,
                color = VintrMusicExtendedTheme.colors.textRegular,
                textAlign = TextAlign.Start,
                maxLines = 1,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DesktopProgressTrack(sliderState: SliderState) {
    val inactiveTrackColor = Gray4
    val activeTrackColor = Bee0

    Canvas(
        modifier = Modifier
            .widthIn(min = ProgressTrackMinWidth)
            .height(ProgressTrackHeight),
    ) {
        val isRtl = layoutDirection == LayoutDirection.Rtl
        val trackHeight = ProgressTrackHeight.toPx()
        val cornerRadius = CornerRadius(trackHeight / 2f, trackHeight / 2f)
        val top = (size.height - trackHeight) / 2f

        drawRoundRect(
            color = inactiveTrackColor,
            topLeft = Offset(0f, top),
            size = Size(size.width, trackHeight),
            cornerRadius = cornerRadius,
        )

        val range = sliderState.valueRange
        val normalizedValue = if (range.endInclusive > range.start) {
            ((sliderState.value - range.start) / (range.endInclusive - range.start))
                .coerceIn(0f, 1f)
        } else {
            0f
        }

        val activeWidth = size.width * normalizedValue
        if (activeWidth > 0f) {
            val activeLeft = if (isRtl) size.width - activeWidth else 0f
            drawRoundRect(
                color = activeTrackColor,
                topLeft = Offset(activeLeft, top),
                size = Size(activeWidth, trackHeight),
                cornerRadius = cornerRadius,
            )
        }
    }
}
