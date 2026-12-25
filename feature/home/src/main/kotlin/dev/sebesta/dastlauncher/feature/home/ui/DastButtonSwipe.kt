package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitVerticalTouchSlopOrCancellation
import androidx.compose.foundation.gestures.verticalDrag
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

internal fun isSwipeUp(travelUpPx: Float, velocityUpPxPerSecond: Float, thresholdPx: Float, flickPxPerSecond: Float) =
    travelUpPx >= thresholdPx ||
        (travelUpPx >= thresholdPx * FLICK_TRAVEL_SHARE && velocityUpPxPerSecond >= flickPxPerSecond)

internal fun swipeProgress(travelUpPx: Float, thresholdPx: Float): Float =
    if (thresholdPx <= 0f) 0f else (travelUpPx / thresholdPx).coerceIn(0f, 1f)

internal fun Modifier.dastSwipeUp(
    threshold: Dp,
    onProgress: (Float) -> Unit,
    onThreshold: () -> Unit,
    onSwipe: () -> Unit,
): Modifier = pointerInput(threshold) {
    val thresholdPx = threshold.toPx()
    val flickPxPerSecond = FLICK_DP_PER_SECOND.dp.toPx()
    awaitEachGesture {
        val down = awaitFirstDown(requireUnconsumed = false)
        val tracker = VelocityTracker()
        var travelUp = 0f
        var reached = false
        fun moved(deltaUp: Float, uptimeMillis: Long, positionY: Float) {
            travelUp = (travelUp + deltaUp).coerceAtLeast(0f)
            tracker.addPosition(uptimeMillis, Offset(0f, positionY))
            onProgress(swipeProgress(travelUp, thresholdPx))
            if (!reached && travelUp >= thresholdPx) {
                reached = true
                onThreshold()
            }
        }
        val slop = awaitVerticalTouchSlopOrCancellation(down.id) { change, overSlop ->
            change.consume()
            moved(-overSlop, change.uptimeMillis, change.position.y)
        }
        val completed = slop != null && verticalDrag(slop.id) { change ->
            val deltaUp = -change.positionChange().y
            change.consume()
            moved(deltaUp, change.uptimeMillis, change.position.y)
        }
        val velocityUp = -tracker.calculateVelocity().y
        onProgress(0f)
        if (completed && isSwipeUp(travelUp, velocityUp, thresholdPx, flickPxPerSecond)) {
            if (!reached) onThreshold()
            onSwipe()
        }
    }
}

private const val FLICK_TRAVEL_SHARE = 0.5f
private const val FLICK_DP_PER_SECOND = 600

internal val SwipeLiftDistance = 10.dp
