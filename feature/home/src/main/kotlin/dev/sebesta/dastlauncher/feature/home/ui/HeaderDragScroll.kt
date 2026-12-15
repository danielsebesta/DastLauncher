package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.ScrollableDefaults
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * A vertical drag on this element scrolls the column [state] belongs to, with the column's own fling at the end. For
 * the glance header, which sits over the column and would otherwise keep a drag that starts on it: in a short landscape
 * window the header is much of the screen, and the rows under it must still be reachable.
 *
 * A drag rather than a second scroll container, so accessibility services still find one scrolling list, the column.
 * Taps and long-presses stay with the element's children.
 */
@Composable
internal fun Modifier.dragScrollsColumn(
    state: LazyListState,
    enabled: Boolean,
    interactionSource: MutableInteractionSource,
): Modifier {
    val fling = ScrollableDefaults.flingBehavior()
    // A finger moves with the content: dragging up scrolls the column forward.
    val drag = rememberDraggableState { delta -> state.dispatchRawDelta(-delta) }
    return draggable(
        state = drag,
        orientation = Orientation.Vertical,
        enabled = enabled,
        interactionSource = interactionSource,
        onDragStopped = { velocity -> state.scroll { with(fling) { performFling(-velocity) } } },
    )
}
