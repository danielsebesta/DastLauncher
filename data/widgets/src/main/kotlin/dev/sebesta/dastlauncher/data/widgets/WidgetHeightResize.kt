package dev.sebesta.dastlauncher.data.widgets

import kotlin.math.roundToInt

object WidgetHeightResize {
    fun step(
        currentDp: Int,
        deltaSteps: Int,
        bounds: WidgetHeightBounds,
    ): Int = bounds.clamp(currentDp + deltaSteps * WidgetHeightMetrics.RESIZE_STEP_DP)

    fun snap(
        heightDp: Int,
        bounds: WidgetHeightBounds,
    ): Int {
        val clamped = bounds.clamp(heightDp)
        if (clamped == bounds.minDp || clamped == bounds.maxDp) return clamped
        val steps = ((clamped - bounds.minDp).toFloat() / WidgetHeightMetrics.RESIZE_STEP_DP).roundToInt()
        return bounds.clamp(bounds.minDp + steps * WidgetHeightMetrics.RESIZE_STEP_DP)
    }
}
