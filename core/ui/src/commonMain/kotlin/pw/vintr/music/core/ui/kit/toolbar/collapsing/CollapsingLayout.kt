package pw.vintr.music.core.ui.kit.toolbar.collapsing

import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.ScrollableDefaults
import androidx.compose.foundation.gestures.ScrollableState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Stable
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.SaverScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.ParentDataModifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntSize
import kotlin.math.max
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

val LocalCollapsingScrollConnection = staticCompositionLocalOf<CollapsingNestedScrollConnection> {
    error("No CollapsingScrollConnection provided")
}

internal val LocalCollapsingContentScrollState = staticCompositionLocalOf<ScrollableState?> { null }

internal val LocalCollapsingLayoutState = staticCompositionLocalOf<CollapsingLayoutState?> { null }

@Stable
class CollapsingLayoutState(
    val toolbarState: CollapsingToolbarState,
    initialOffsetY: Int = 0
) {
    val offsetY: Int
        get() = offsetYState.intValue

    internal val offsetYState = mutableIntStateOf(initialOffsetY)

    internal var contentBounds: IntSize = IntSize.Zero
}

private class CollapsingToolbarLayoutStateSaver : Saver<CollapsingLayoutState, List<Int>> {
    override fun restore(value: List<Int>): CollapsingLayoutState =
        CollapsingLayoutState(
            CollapsingToolbarState(
                initialHeight = value.getOrElse(0) { Int.MAX_VALUE },
                initialMaxHeight = value.getOrElse(1) { Int.MAX_VALUE },
                initialMinHeight = value.getOrElse(2) { 0 }
            ),
            value.getOrElse(3) { 0 }
        )

    override fun SaverScope.save(value: CollapsingLayoutState): List<Int> =
        listOf(
            value.toolbarState.height,
            value.toolbarState.maxHeight,
            value.toolbarState.minHeight,
            value.offsetY,
        )
}

@Composable
fun rememberCollapsingLayoutState(
    toolbarState: CollapsingToolbarState = rememberCollapsingToolbarState()
): CollapsingLayoutState {
    return rememberSaveable(toolbarState, saver = CollapsingToolbarLayoutStateSaver()) {
        CollapsingLayoutState(toolbarState)
    }
}

interface CollapsingToolbarScaffoldScope {
    fun Modifier.align(alignment: Alignment): Modifier
}

@Composable
fun CollapsingLayout(
    modifier: Modifier,
    state: CollapsingLayoutState,
    scrollStrategy: ScrollStrategy,
    snap: Boolean = true,
    enabled: Boolean = true,
    toolbarModifier: Modifier = Modifier,
    toolbarClipToBounds: Boolean = true,
    contentScrollState: ScrollableState? = null,
    toolbar: @Composable CollapsingToolbarScope.() -> Unit,
    body: @Composable CollapsingToolbarScaffoldScope.() -> Unit
) {
    val flingBehavior = ScrollableDefaults.flingBehavior()
    val layoutDirection = LocalLayoutDirection.current
    val reverseDirection = ScrollableDefaults.reverseDirection(
        layoutDirection = layoutDirection,
        orientation = Orientation.Vertical,
        reverseScrolling = false,
    )

    val nestedScrollConnection = remember(scrollStrategy, state, snap) {
        scrollStrategy.create(state.offsetYState, state.toolbarState, flingBehavior, snap)
    }

    val toolbarState = state.toolbarState

    CompositionLocalProvider(
        LocalCollapsingScrollConnection provides nestedScrollConnection,
        LocalCollapsingContentScrollState provides contentScrollState,
        LocalCollapsingLayoutState provides state,
    ) {
        Layout(
            content = {
                CollapsingToolbar(
                    modifier = toolbarModifier,
                    clipToBounds = toolbarClipToBounds,
                    collapsingToolbarState = toolbarState,
                ) {
                    toolbar()
                }

                CollapsingToolbarScaffoldScopeInstance.body()
            },
            modifier = modifier
                .then(
                    if (enabled) {
                        Modifier
                            .nestedScroll(nestedScrollConnection)
                            .collapsingUnconsumedWheelScroll(
                                connection = nestedScrollConnection,
                                contentScrollState = contentScrollState,
                                layoutState = state,
                                reverseDirection = reverseDirection,
                            )
                    } else {
                        Modifier
                    }
                )
        ) { measurables, constraints ->
            check(measurables.size >= 2) {
                "the number of children should be at least 2: toolbar, (at least one) body"
            }

            val toolbarConstraints = constraints.copy(
                minWidth = 0,
                minHeight = 0
            )
            val toolbarPlaceable = measurables[0].measure(toolbarConstraints)
            val toolbarHeight = toolbarPlaceable.height
            // Body is placed at toolbarHeight + offsetY. Size it to the remaining
            // slot so list contentPadding stays inside the visible layout even
            // while an ExitUntilCollapsed header cannot collapse any further.
            val bodyTop = (toolbarHeight + state.offsetY).coerceAtLeast(0)
            val bodyConstraints = constraints.copy(
                minWidth = 0,
                minHeight = 0,
                maxHeight = (constraints.maxHeight - bodyTop).coerceAtLeast(0),
            )

            val bodyMeasurables = measurables.subList(1, measurables.size)
            val childrenAlignments = bodyMeasurables.map {
                (it.parentData as? ScaffoldParentData)?.alignment
            }
            val bodyPlaceableList = bodyMeasurables.map {
                it.measure(bodyConstraints)
            }
            val bodyWidth = bodyPlaceableList.maxOfOrNull { it.width } ?: 0
            val bodyHeight = bodyPlaceableList.maxOfOrNull { it.height } ?: 0
            state.contentBounds = IntSize(bodyWidth, bodyHeight)

            val width = max(
                toolbarPlaceable.width,
                bodyPlaceableList.maxOfOrNull { it.width } ?: 0
            ).coerceIn(constraints.minWidth, constraints.maxWidth)

            val height = max(
                toolbarHeight,
                bodyTop + bodyHeight,
            ).coerceIn(constraints.minHeight, constraints.maxHeight)

            layout(width, height) {
                bodyPlaceableList.forEachIndexed { index, placeable ->
                    val alignment = childrenAlignments[index]

                    if (alignment == null) {
                        placeable.placeRelative(0, toolbarHeight + state.offsetY)
                    } else {
                        val offset = alignment.align(
                            size = IntSize(placeable.width, placeable.height),
                            space = IntSize(width, height),
                            layoutDirection = layoutDirection
                        )
                        placeable.place(offset)
                    }
                }
                toolbarPlaceable.placeRelative(0, state.offsetY)
            }
        }
    }
}

internal object CollapsingToolbarScaffoldScopeInstance : CollapsingToolbarScaffoldScope {
    override fun Modifier.align(
        alignment: Alignment
    ): Modifier = this.then(ScaffoldChildAlignmentModifier(alignment))
}

private class ScaffoldChildAlignmentModifier(
    private val alignment: Alignment
) : ParentDataModifier {
    override fun Density.modifyParentData(parentData: Any?): Any {
        return (parentData as? ScaffoldParentData) ?: ScaffoldParentData(alignment)
    }
}

private data class ScaffoldParentData(
    var alignment: Alignment? = null
)

/**
 * The list refuses mouse-wheel events once it sits at scroll position 0
 * (`canScrollBackward == false`). Nested-scroll leftover then never reaches the
 * collapsing toolbar, so a half-expanded header stays stuck until the pointer
 * moves onto the header itself.
 */
private fun Modifier.collapsingUnconsumedWheelScroll(
    connection: CollapsingNestedScrollConnection,
    contentScrollState: ScrollableState?,
    layoutState: CollapsingLayoutState,
    reverseDirection: Boolean,
) = pointerInput(connection, contentScrollState, layoutState, reverseDirection) {
    val wheelChannel = Channel<WheelScrollDelta>(capacity = Channel.UNLIMITED)

    fun wheelBounds(): IntSize {
        val contentBounds = layoutState.contentBounds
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
                if (event.type != PointerEventType.Scroll) continue
                if (event.changes.any { it.isConsumed }) continue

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
                event.changes.forEach { it.consume() }
            }
        }
    }
}
