package pw.vintr.music.core.ui.kit.equalizer

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview
import pw.vintr.music.core.ui.resources.Res
import pw.vintr.music.core.ui.resources.hz
import pw.vintr.music.core.ui.resources.khz
import pw.vintr.music.core.ui.theme.Gilroy10
import pw.vintr.music.core.ui.theme.Gradient0
import pw.vintr.music.core.ui.theme.Gradient1
import pw.vintr.music.core.ui.theme.VintrMusicExtendedTheme
import pw.vintr.music.core.ui.tools.extension.escapePadding

@OptIn(ExperimentalMaterial3Api::class)
@Composable
@Preview
fun EqualizerBandSlider(
    modifier: Modifier = Modifier,
    isActive: Boolean = true,
    currentLevel: Float = 500f,
    lowerLevel: Float = 0f,
    upperLevel: Float = 1000f,
    centerFrequency: Int = 60,
    onValueChange: (Float) -> Unit = {},
    onValueChangeFinished: () -> Unit = {},
) {
    CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) {
        Column(
            modifier = modifier,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Slider(
                modifier = Modifier
                    .height(200.dp)
                    .escapePadding(vertical = 16.dp)
                    .graphicsLayer {
                        rotationZ = 270f
                        transformOrigin = TransformOrigin(0f, 0f)
                    }
                    .layout { measurable, constraints ->
                        val placeable = measurable.measure(
                            Constraints(
                                minWidth = constraints.minHeight,
                                maxWidth = constraints.maxHeight,
                                minHeight = constraints.minWidth,
                                maxHeight = constraints.maxWidth,
                            )
                        )
                        layout(placeable.height, placeable.width) {
                            placeable.place(-placeable.width, 0)
                        }
                    },
                value = currentLevel,
                onValueChange = { onValueChange(it) },
                onValueChangeFinished = { onValueChangeFinished() },
                valueRange = lowerLevel..upperLevel,
                track = { sliderState ->
                    SliderTrack(
                        sliderState = sliderState,
                        activeTrackBrush = if (isActive) {
                            Brush.horizontalGradient(listOf(Gradient0, Gradient1))
                        } else {
                            SolidColor(VintrMusicExtendedTheme.colors.equalizerInactiveSliderColor)
                        }
                    )
                },
                thumb = {
                    Spacer(Modifier.size(32.dp))
                }
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = buildString {
                    if (centerFrequency >= 1000000) {
                        append(centerFrequency / 1000000)
                        append(stringResource(Res.string.khz))
                    } else {
                        append(centerFrequency / 1000)
                        append(stringResource(Res.string.hz))
                    }
                },
                style = Gilroy10,
                color = VintrMusicExtendedTheme.colors.textRegular
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SliderTrack(sliderState: SliderState, activeTrackBrush: Brush) {
    val inactiveTrackColor = VintrMusicExtendedTheme.colors
        .equalizerSliderBackground
        .copy(alpha = 0.5f)

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(32.dp)
            .clip(RoundedCornerShape(4.dp)),
    ) {
        val isRtl = layoutDirection == LayoutDirection.Rtl
        val sliderLeft = Offset(0f, center.y)
        val sliderRight = Offset(size.width, center.y)
        val sliderStart = if (isRtl) sliderRight else sliderLeft
        val sliderEnd = if (isRtl) sliderLeft else sliderRight

        val trackStrokeWidth = 36.dp.toPx()

        drawLine(
            inactiveTrackColor,
            sliderStart,
            sliderEnd,
            trackStrokeWidth,
        )

        val normalizedValue = (sliderState.value - sliderState.valueRange.start) /
                (sliderState.valueRange.endInclusive - sliderState.valueRange.start)

        val activeSliderValueStart = Offset(
            x = sliderStart.x,
            y = center.y
        )

        val activeSliderValueEnd = Offset(
            x = sliderStart.x + (sliderEnd.x - sliderStart.x) * normalizedValue,
            y = center.y
        )

        drawLine(
            activeTrackBrush,
            activeSliderValueStart,
            activeSliderValueEnd,
            trackStrokeWidth,
        )
    }
}
