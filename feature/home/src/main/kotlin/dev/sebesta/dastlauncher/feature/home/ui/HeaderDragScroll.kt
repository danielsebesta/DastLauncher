package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.ScrollableDefaults
import androidx.compose.foundation.gestures.ScrollableState
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
internal fun Modifier.dragScrollsColumn(
    state: ScrollableState,
    enabled: Boolean,
    interactionSource: MutableInteractionSource,
): Modifier {
    val fling = ScrollableDefaults.flingBehavior()
    val drag = rememberDraggableState { delta -> state.dispatchRawDelta(-delta) }
    return draggable(
        state = drag,
        orientation = Orientation.Vertical,
        enabled = enabled,
        interactionSource = interactionSource,
        onDragStopped = { velocity -> state.scroll { with(fling) { performFling(-velocity) } } },
    )
}
