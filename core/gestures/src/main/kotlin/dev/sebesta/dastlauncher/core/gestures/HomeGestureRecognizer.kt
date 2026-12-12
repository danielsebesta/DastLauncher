package dev.sebesta.dastlauncher.core.gestures

import kotlin.math.abs

/**
 * Recognises home and row gestures from a touch trace in dp.
 * Platform timings and scroll/region facts come from the caller; this class owns no Android types.
 */
class HomeGestureRecognizer(
    private val timings: PlatformTimings,
) {
    private var pointer: ActivePointer? = null
    private var pendingFirstTap: FirstTap? = null

    fun onDown(xDp: Float, yDp: Float, timeMs: Long, context: GestureTouchContext): GestureFeedback {
        pointer = ActivePointer(
            startX = xDp,
            startY = yDp,
            startTimeMs = timeMs,
            context = context,
            lastX = xDp,
            lastY = yDp,
            lastTimeMs = timeMs,
        )
        return GestureFeedback.None
    }

    fun onMove(xDp: Float, yDp: Float, timeMs: Long): GestureFeedback {
        val active = pointer ?: return GestureFeedback.None
        active.lastX = xDp
        active.lastY = yDp
        active.lastTimeMs = timeMs
        if (active.consumed || active.longPressFired || active.context.origin.blocksHomeGestures()) {
            return GestureFeedback.None
        }
        val dx = xDp - active.startX
        val dy = yDp - active.startY
        if (!active.pastSlop && hypot(dx, dy) > timings.touchSlopDp) {
            active.pastSlop = true
            active.axis = classifyAxis(dx, dy, active.context.origin)
        }
        return if (!active.pastSlop) {
            maybeFireLongPress(active, timeMs)
        } else {
            when (active.context.origin) {
                TouchOrigin.EmptySpace -> SwipeArming.trackVertical(active, dy)
                TouchOrigin.AppRow -> SwipeArming.trackRow(active, dx)
                else -> GestureFeedback.None
            }
        }
    }

    /**
     * Call while the finger is still down so long-press can fire at the system timeout without needing a move.
     */
    fun onTick(timeMs: Long): GestureFeedback {
        val active = pointer ?: return GestureFeedback.None
        val waiting = !active.consumed && !active.longPressFired && !active.pastSlop &&
            active.context.origin == TouchOrigin.EmptySpace
        return if (waiting) maybeFireLongPress(active, timeMs) else GestureFeedback.None
    }

    fun onUp(
        xDp: Float,
        yDp: Float,
        timeMs: Long,
        velocityXDpPerS: Float,
        velocityYDpPerS: Float,
    ): GestureOutcome {
        val active = pointer
        pointer = null
        if (active == null) {
            return GestureOutcome.None
        }
        active.lastX = xDp
        active.lastY = yDp
        active.lastTimeMs = timeMs
        if (active.longPressFired || active.consumed || active.context.origin.blocksHomeGestures()) {
            pendingFirstTap = null
            return GestureOutcome.None
        }
        return when (active.context.origin) {
            TouchOrigin.EmptySpace -> resolveEmptySpaceUp(active, timeMs, velocityYDpPerS)

            TouchOrigin.AppRow -> resolveRowUp(active)

            else -> {
                pendingFirstTap = null
                GestureOutcome.None
            }
        }
    }

    fun onCancel(): GestureOutcome {
        pointer = null
        pendingFirstTap = null
        return GestureOutcome.None
    }

    private fun maybeFireLongPress(active: ActivePointer, timeMs: Long): GestureFeedback {
        val ready = active.context.origin == TouchOrigin.EmptySpace &&
            timeMs - active.startTimeMs >= timings.longPressTimeoutMs
        if (!ready) {
            return GestureFeedback.None
        }
        active.longPressFired = true
        pendingFirstTap = null
        return GestureFeedback.LongPressRecognized
    }

    private fun resolveEmptySpaceUp(
        active: ActivePointer,
        timeMs: Long,
        velocityYDpPerS: Float,
    ): GestureOutcome {
        if (!active.pastSlop) {
            return resolveTap(active, timeMs)
        }
        pendingFirstTap = null
        val dy = active.lastY - active.startY
        val direction = if (dy < 0f) ConfigurableGesture.SwipeUp else ConfigurableGesture.SwipeDown
        val blocked = active.axis != GestureAxis.Vertical || scrollBlocks(active.context, direction)
        if (blocked) {
            return GestureOutcome.None
        }
        val travel = abs(dy)
        return if (meetsVerticalThreshold(travel, velocityYDpPerS, active.everArmed, active.thresholdArmed)) {
            GestureOutcome.Recognized(direction)
        } else {
            GestureOutcome.None
        }
    }

    private fun resolveRowUp(active: ActivePointer): GestureOutcome {
        pendingFirstTap = null
        if (!active.pastSlop || active.axis != GestureAxis.Horizontal) {
            return GestureOutcome.None
        }
        val dx = active.lastX - active.startX
        val gesture = rowGestureFor(dx, active.context.thumbSide)
        val travel = abs(dx)
        return if (meetsRowThreshold(travel, active.thresholdArmed)) {
            GestureOutcome.Recognized(gesture)
        } else {
            GestureOutcome.None
        }
    }

    private fun resolveTap(active: ActivePointer, timeMs: Long): GestureOutcome {
        if (timeMs - active.startTimeMs >= timings.longPressTimeoutMs) {
            pendingFirstTap = null
            return GestureOutcome.None
        }
        val first = pendingFirstTap
        val isDouble = first != null &&
            timeMs - first.endTimeMs <= timings.doubleTapTimeoutMs &&
            hypot(active.startX - first.xDp, active.startY - first.yDp) <= timings.doubleTapSlopDp
        if (isDouble) {
            pendingFirstTap = null
            return GestureOutcome.Recognized(ConfigurableGesture.DoubleTap)
        }
        pendingFirstTap = FirstTap(active.startX, active.startY, timeMs)
        return GestureOutcome.None
    }

    private data class FirstTap(
        val xDp: Float,
        val yDp: Float,
        val endTimeMs: Long,
    )
}
