package pw.vintr.music.core.ui.kit.toolbar.collapsing

import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.ScrollableDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.IntSize
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

@Composable
fun Modifier.collapsingToolbarScrollConnection(
    coroutineScope: CoroutineScope,
    connection: CollapsingNestedScrollConnection,
): Modifier {
    val contentScrollState = LocalCollapsingContentScrollState.current
    val layoutState = LocalCollapsingLayoutState.current
    val reverseDirection = ScrollableDefaults.reverseDirection(
        layoutDirection = LocalLayoutDirection.current,
        orientation = Orientation.Vertical,
        reverseScrolling = false,
    )

    return this.pointerInput(
        coroutineScope,
        connection,
        contentScrollState,
        layoutState,
        reverseDirection,
    ) {
        var previousY = 0f
        var lastDelta = 0f
        var dragging = false
        val wheelChannel = Channel<WheelScrollDelta>(capacity = Channel.UNLIMITED)

        fun applyDragDelta(delta: Float) {
            val targetOffset = Offset(x = 0f, y = -delta)
            if (delta > 0f) {
                connection.onPreScroll(
                    available = targetOffset,
                    source = NestedScrollSource.UserInput,
                )
            } else {
                connection.onPostScroll(
                    consumed = Offset.Zero,
                    available = targetOffset,
                    source = NestedScrollSource.UserInput,
                )
            }
        }

        fun wheelBounds(): IntSize {
            val contentBounds = layoutState?.contentBounds ?: IntSize.Zero
            return if (contentBounds.height > 0 && contentBounds.width > 0) {
                contentBounds
            } else {
                size
            }
        }

        coroutineScope {
            launch {
                processWheelScrolls(
                    channel = wheelChannel,
                    reverseDirection = reverseDirection,
                    density = this@pointerInput,
                    applyDelta = { delta ->
                        applyCollapsingWheelScroll(
                            nestedDeltaY = delta.reverseIfNeeded(reverseDirection),
                            reverseDirection = reverseDirection,
                            connection = connection,
                            contentScrollState = contentScrollState,
                        )
                    },
                )
            }

            awaitPointerEventScope {
                while (true) {
                    val event = awaitPointerEvent()
                    val change = event.changes.firstOrNull() ?: continue

                    when (event.type) {
                        PointerEventType.Press -> {
                            dragging = true
                            previousY = change.position.y
                            lastDelta = 0f
                        }
                        PointerEventType.Move -> {
                            // Desktop hover also emits Move without a pressed button.
                            if (!change.pressed) {
                                previousY = change.position.y
                                lastDelta = 0f
                                continue
                            }

                            if (!dragging) {
                                dragging = true
                                previousY = change.position.y
                                lastDelta = 0f
                                continue
                            }

                            val currentY = change.position.y
                            val delta = previousY - currentY
                            applyDragDelta(delta)
                            previousY = currentY
                            lastDelta = delta
                        }
                        PointerEventType.Release -> {
                            if (dragging && lastDelta != 0f) {
                                coroutineScope.launch {
                                    connection.snap()
                                }
                            }
                            dragging = false
                            lastDelta = 0f
                        }
                        PointerEventType.Scroll -> {
                            val scrollDelta = event.calculateCollapsingMouseWheelScroll(
                                bounds = wheelBounds(),
                                density = this@pointerInput,
                            )
                            if (scrollDelta.toVerticalDelta(reverseDirection) != 0f) {
                                wheelChannel.trySend(
                                    WheelScrollDelta(
                                        value = scrollDelta,
                                        shouldApplyImmediately = !isCollapsingSmoothScrollingEnabled ||
                                            event.isPreciseCollapsingWheelScroll(),
                                    )
                                )
                            }
                            change.consume()
                        }
                        PointerEventType.Exit -> {
                            if (!change.pressed) {
                                dragging = false
                                lastDelta = 0f
                            }
                        }
                        else -> Unit
                    }
                }
            }
        }
    }
}
