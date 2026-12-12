package dev.sebesta.dastlauncher.core.gestures

import kotlin.math.abs

/** Updates threshold-armed state for a vertical or row swipe and returns haptic feedback. */
internal object SwipeArming {
    fun trackVertical(pointer: ActivePointer, dy: Float): GestureFeedback {
        if (pointer.axis != GestureAxis.Vertical) {
            return GestureFeedback.None
        }
        val direction = if (dy < 0f) ConfigurableGesture.SwipeUp else ConfigurableGesture.SwipeDown
        if (scrollBlocks(pointer.context, direction)) {
            pointer.consumed = true
            return GestureFeedback.None
        }
        return updateArming(pointer, abs(dy), GestureThresholds.VERTICAL_DISTANCE_DP, direction)
    }

    fun trackRow(pointer: ActivePointer, dx: Float): GestureFeedback {
        if (pointer.axis != GestureAxis.Horizontal) {
            return GestureFeedback.None
        }
        val gesture = rowGestureFor(dx, pointer.context.thumbSide)
        return updateArming(pointer, abs(dx), GestureThresholds.ROW_DISTANCE_DP, gesture)
    }

    private fun updateArming(
        pointer: ActivePointer,
        travel: Float,
        markDp: Float,
        gesture: ConfigurableGesture,
    ): GestureFeedback {
        val wasArmed = pointer.thresholdArmed
        val nowArmed = travel >= markDp
        pointer.thresholdArmed = nowArmed
        when {
            nowArmed && !wasArmed -> {
                pointer.everArmed = true
                pointer.armedGesture = gesture
            }

            nowArmed -> pointer.armedGesture = gesture
        }
        return when {
            nowArmed && !wasArmed -> GestureFeedback.ThresholdArmed(gesture)
            !nowArmed && wasArmed -> GestureFeedback.ThresholdDisarmed(pointer.armedGesture ?: gesture)
            else -> GestureFeedback.None
        }
    }
}
