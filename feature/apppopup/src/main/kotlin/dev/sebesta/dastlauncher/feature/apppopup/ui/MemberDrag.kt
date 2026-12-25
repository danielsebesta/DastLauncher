package dev.sebesta.dastlauncher.feature.apppopup.ui

import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import dev.sebesta.dastlauncher.core.designsystem.haptics.DastHaptic
import dev.sebesta.dastlauncher.core.designsystem.haptics.rememberDastHaptics
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes

@Composable
internal fun Modifier.dragsMember(
    memberId: String,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onMove: (up: Boolean) -> Unit,
): Modifier {
    val haptics by rememberUpdatedState(rememberDastHaptics())
    val upIsFree by rememberUpdatedState(canMoveUp)
    val downIsFree by rememberUpdatedState(canMoveDown)
    val move by rememberUpdatedState(onMove)
    return pointerInput(memberId) {
        var accumulated = 0f
        val threshold = Sizes.AppRowMinHeight.toPx()
        detectVerticalDragGestures(
            onDragStart = { haptics.perform(DastHaptic.Snap) },
            onDragEnd = { accumulated = 0f },
            onVerticalDrag = { _, amount ->
                accumulated += amount
                val up = accumulated <= -threshold
                if (up || accumulated >= threshold) {
                    if (if (up) upIsFree else downIsFree) haptics.perform(DastHaptic.Snap)
                    move(up)
                    accumulated = 0f
                }
            },
        )
    }
}
