package dev.sebesta.dastlauncher.feature.search.ui

import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.core.designsystem.haptics.DastHaptic
import dev.sebesta.dastlauncher.core.designsystem.haptics.rememberDastHaptics

@Composable
internal fun Modifier.pullToClose(onClose: () -> Unit): Modifier {
    val density = LocalDensity.current
    val haptics = rememberDastHaptics()
    val currentHaptics by rememberUpdatedState(haptics)
    val currentOnClose by rememberUpdatedState(onClose)
    val pull = remember(density) {
        with(density) {
            PullToClose(
                distance = CloseDistance.toPx(),
                flingDistance = FlingDistance.toPx(),
                flingVelocity = FlingVelocity.toPx(),
                onClose = {
                    currentHaptics.perform(DastHaptic.GestureThreshold)
                    currentOnClose()
                },
            )
        }
    }
    return nestedScroll(pull).draggable(
        state = rememberDraggableState(pull::pull),
        orientation = Orientation.Vertical,
        onDragStopped = { velocity -> pull.release(velocity) },
    )
}

private val CloseDistance = 72.dp
private val FlingDistance = 24.dp
private val FlingVelocity = 800.dp
