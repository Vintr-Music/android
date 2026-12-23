package pw.vintr.music.core.ui.kit.toolbar.collapsing

import androidx.compose.animation.core.AnimationState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateTo
import androidx.compose.animation.core.copy
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.ScrollableState
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.roundToInt
import kotlin.math.sign
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.withTimeoutOrNull

private val AnimationThreshold = 6.dp
private val AnimationSpeed = 1.dp
private const val MaxAnimationDuration = 100
private const val ScrollProgressTimeout = 50L
private const val VerticalAxisThresholdAngle = PI / 4

internal data class WheelScrollDelta(
    val value: Offset,
    val shouldApplyImmediately: Boolean,
) {
    operator fun plus(other: WheelScrollDelta) = WheelScrollDelta(
        value = value + other.value,
        shouldApplyImmediately = shouldApplyImmediately,
    )
}

internal fun applyCollapsingWheelScroll(
    nestedDeltaY: Float,
    reverseDirection: Boolean,
    connection: CollapsingNestedScrollConnection,
    contentScrollState: ScrollableState?,
) {
    if (nestedDeltaY == 0f || nestedDeltaY.isNaN()) return

    val available = Offset(x = 0f, y = nestedDeltaY)
    val consumedByPreScroll = connection.onPreScroll(
        available = available,
        source = NestedScrollSource.UserInput,
    )
    val remainingAfterPreScroll = available - consumedByPreScroll
    val listDelta = remainingAfterPreScroll.y.reverseIfNeeded(reverseDirection)
    val consumedByList = contentScrollState?.dispatchRawDelta(listDelta) ?: 0f
    val consumedBySelfScroll = Offset(
        x = 0f,
        y = consumedByList.reverseIfNeeded(reverseDirection),
    )
    val remainingAfterSelfScroll = remainingAfterPreScroll - consumedBySelfScroll
    connection.onPostScroll(
        consumed = consumedBySelfScroll,
        available = remainingAfterSelfScroll,
        source = NestedScrollSource.UserInput,
    )
}

internal suspend fun processWheelScrolls(
    channel: Channel<WheelScrollDelta>,
    reverseDirection: Boolean,
    density: Density,
    applyDelta: (Float) -> Unit,
) {
    while (true) {
        val first = channel.receive()
        var targetScrollDelta = first
        channel.sumOrNull()?.let { targetScrollDelta += it }

        var targetValue = targetScrollDelta.value.toVerticalDelta(reverseDirection)
        if (targetValue.isLowScrollingDelta()) continue

        var animationState = AnimationState(0f)

        suspend fun waitNextScrollDelta(timeoutMillis: Long): Boolean {
            if (timeoutMillis < 0) return false
            return withTimeoutOrNull(timeoutMillis) { channel.receive() }
                ?.let { next ->
                    val previousImmediate = targetScrollDelta.shouldApplyImmediately
                    targetScrollDelta = next.copy(shouldApplyImmediately = previousImmediate)
                    targetValue = targetScrollDelta.value.toVerticalDelta(reverseDirection)
                    animationState = AnimationState(0f)
                    !targetValue.isLowScrollingDelta()
                } ?: false
        }

        var requiredAnimation = true
        while (requiredAnimation) {
            requiredAnimation = false
            val leftover = targetValue - animationState.value
            val threshold = with(density) { AnimationThreshold.toPx() }
            val speed = with(density) { AnimationSpeed.toPx() }

            if (targetScrollDelta.shouldApplyImmediately || abs(leftover) < threshold) {
                applyDelta(leftover)
                requiredAnimation = waitNextScrollDelta(ScrollProgressTimeout)
            } else {
                val instantDelta = sign(leftover) * threshold
                applyDelta(instantDelta)
                animationState = animationState.copy(value = animationState.value + instantDelta)

                val durationMillis = (abs(targetValue - animationState.value) / speed)
                    .roundToInt()
                    .coerceAtMost(MaxAnimationDuration)

                var lastValue = animationState.value
                animationState.animateTo(
                    targetValue = targetValue,
                    animationSpec = tween(
                        durationMillis = durationMillis,
                        easing = LinearEasing,
                    ),
                    sequentialAnimation = true,
                ) {
                    val delta = value - lastValue
                    if (!delta.isLowScrollingDelta()) {
                        applyDelta(delta)
                        lastValue += delta
                    }
                    val nextScrollDelta = channel.sumOrNull()
                    if (nextScrollDelta != null) {
                        targetScrollDelta += nextScrollDelta
                        targetValue = targetScrollDelta.value.toVerticalDelta(reverseDirection)
                        requiredAnimation = !(targetValue - lastValue).isLowScrollingDelta()
                        cancelAnimation()
                    }
                }

                if (!requiredAnimation) {
                    requiredAnimation = waitNextScrollDelta(ScrollProgressTimeout - durationMillis)
                }
            }
        }
    }
}

internal fun Channel<WheelScrollDelta>.sumOrNull(): WheelScrollDelta? {
    var sum: WheelScrollDelta? = null
    while (true) {
        val next = tryReceive().getOrNull() ?: break
        sum = if (sum == null) next else sum + next
    }
    return sum
}

internal fun Offset.toVerticalDelta(reverseDirection: Boolean): Float {
    val reversed = if (reverseDirection) this * -1f else this
    val angle = atan2(abs(reversed.y), abs(reversed.x))
    return if (angle >= VerticalAxisThresholdAngle) reversed.y else 0f
}

internal fun Float.reverseIfNeeded(reverseDirection: Boolean): Float =
    if (reverseDirection) this * -1f else this

internal fun Float.isLowScrollingDelta(): Boolean = isNaN() || abs(this) < 0.5f
