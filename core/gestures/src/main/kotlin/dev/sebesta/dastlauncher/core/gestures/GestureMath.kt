package dev.sebesta.dastlauncher.core.gestures

import dev.sebesta.dastlauncher.core.model.ThumbSide
import kotlin.math.abs
import kotlin.math.sqrt

internal fun TouchOrigin.blocksHomeGestures(): Boolean = when (this) {
    TouchOrigin.RailStrip, TouchOrigin.WidgetDrag, TouchOrigin.SystemGestureRegion -> true
    TouchOrigin.EmptySpace, TouchOrigin.AppRow -> false
}

internal fun scrollBlocks(context: GestureTouchContext, direction: ConfigurableGesture): Boolean = when (direction) {
    ConfigurableGesture.SwipeUp -> context.canScrollUp
    ConfigurableGesture.SwipeDown -> context.canScrollDown
    else -> false
}

internal fun classifyAxis(dx: Float, dy: Float, origin: TouchOrigin): GestureAxis {
    val absX = abs(dx)
    val absY = abs(dy)
    val horizontalRatio = if (origin == TouchOrigin.AppRow) {
        GestureThresholds.ROW_AXIS_DOMINANCE_RATIO
    } else {
        GestureThresholds.AXIS_DOMINANCE_RATIO
    }
    return when {
        absY > absX * GestureThresholds.AXIS_DOMINANCE_RATIO -> GestureAxis.Vertical
        absX > absY * horizontalRatio -> GestureAxis.Horizontal
        else -> GestureAxis.Undecided
    }
}

internal fun hypot(dx: Float, dy: Float): Float = sqrt(dx * dx + dy * dy)

internal fun rowGestureFor(dx: Float, thumbSide: ThumbSide): ConfigurableGesture {
    val towardThumb = when (thumbSide) {
        ThumbSide.Right -> dx > 0f
        ThumbSide.Left -> dx < 0f
    }
    return if (towardThumb) {
        ConfigurableGesture.RowSwipeTowardThumb
    } else {
        ConfigurableGesture.RowSwipeTowardOther
    }
}

internal fun meetsVerticalThreshold(
    travel: Float,
    velocityYDpPerS: Float,
    everArmed: Boolean,
    armedNow: Boolean,
): Boolean {
    if (armedNow && travel >= GestureThresholds.VERTICAL_DISTANCE_DP) {
        return true
    }
    // Crossing then dropping under the mark cancels; the fling path is only for never-armed swipes.
    if (everArmed) {
        return false
    }
    return travel >= GestureThresholds.VERTICAL_FLING_DISTANCE_DP &&
        abs(velocityYDpPerS) >= GestureThresholds.VERTICAL_FLING_SPEED_DP_PER_S
}

internal fun meetsRowThreshold(travel: Float, armedNow: Boolean): Boolean =
    armedNow && travel >= GestureThresholds.ROW_DISTANCE_DP
