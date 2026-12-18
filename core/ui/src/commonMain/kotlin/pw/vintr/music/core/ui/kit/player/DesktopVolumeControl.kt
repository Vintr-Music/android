package pw.vintr.music.core.ui.kit.player

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SliderState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.painterResource
import pw.vintr.music.core.ui.resources.Res
import pw.vintr.music.core.ui.resources.ic_volume_up
import pw.vintr.music.core.ui.theme.Bee0
import pw.vintr.music.core.ui.theme.Gray4
import pw.vintr.music.core.ui.theme.VintrMusicExtendedTheme

private val VolumeTrackWidth = 120.dp
private val VolumeTrackHeight = 4.dp
private val VolumeThumbRadius = 7.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DesktopVolumeControl(
    modifier: Modifier = Modifier,
    volume: Float,
    onVolumeChange: (Float) -> Unit,
) {
    Row(
        modifier = modifier.width(144.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Icon(
            modifier = Modifier.size(24.dp),
            painter = painterResource(Res.drawable.ic_volume_up),
            contentDescription = null,
            tint = VintrMusicExtendedTheme.colors.textRegular,
        )
        Slider(
            modifier = Modifier
                .width(VolumeTrackWidth)
                .height(28.dp),
            value = volume.coerceIn(0f, 1f),
            onValueChange = onVolumeChange,
            valueRange = 0f..1f,
            colors = SliderDefaults.colors(
                thumbColor = Color.Transparent,
                activeTrackColor = Color.Transparent,
                inactiveTrackColor = Color.Transparent,
            ),
            track = { sliderState ->
                DesktopVolumeTrack(sliderState = sliderState)
            },
            thumb = {
                Canvas(modifier = Modifier.size(VolumeThumbRadius * 2)) {
                    drawCircle(color = Bee0)
                }
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DesktopVolumeTrack(sliderState: SliderState) {
    val inactiveTrackColor = Gray4
    val activeTrackColor = Bee0

    Canvas(
        modifier = Modifier
            .width(VolumeTrackWidth)
            .height(VolumeTrackHeight),
    ) {
        val isRtl = layoutDirection == LayoutDirection.Rtl
        val trackHeight = VolumeTrackHeight.toPx()
        val cornerRadius = CornerRadius(trackHeight / 2f, trackHeight / 2f)
        val top = (size.height - trackHeight) / 2f

        drawRoundRect(
            color = inactiveTrackColor,
            topLeft = Offset(0f, top),
            size = Size(size.width, trackHeight),
            cornerRadius = cornerRadius,
        )

        val normalizedValue = ((sliderState.value - sliderState.valueRange.start) /
            (sliderState.valueRange.endInclusive - sliderState.valueRange.start))
            .coerceIn(0f, 1f)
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
