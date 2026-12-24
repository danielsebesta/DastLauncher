package dev.sebesta.dastlauncher.feature.apppopup.ui

import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.core.designsystem.haptics.DastHaptic
import dev.sebesta.dastlauncher.core.designsystem.haptics.rememberDastHaptics
import kotlin.math.abs

@Composable
internal fun Modifier.closesOnSideSwipe(onClose: () -> Unit): Modifier {
    val haptics = rememberDastHaptics()
    val distance = with(LocalDensity.current) { SideSwipeDistance.toPx() }
    val moved = remember { mutableFloatStateOf(0f) }
    return draggable(
        state = rememberDraggableState { delta ->
            val before = abs(moved.floatValue)
            moved.floatValue += delta
            if (before < distance && abs(moved.floatValue) >= distance) {
                haptics.perform(DastHaptic.GestureThreshold)
                onClose()
            }
        },
        orientation = Orientation.Horizontal,
        onDragStarted = { moved.floatValue = 0f },
    )
}

private val SideSwipeDistance = 32.dp
