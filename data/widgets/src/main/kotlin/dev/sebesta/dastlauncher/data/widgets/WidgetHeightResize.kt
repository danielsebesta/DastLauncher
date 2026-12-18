package dev.sebesta.dastlauncher.data.widgets

import kotlin.math.roundToInt

/** Height changes in 16 dp steps, clamped to [bounds]. */
object WidgetHeightResize {
    fun step(
        currentDp: Int,
        deltaSteps: Int,
        bounds: WidgetHeightBounds,
    ): Int = bounds.clamp(currentDp + deltaSteps * WidgetHeightMetrics.RESIZE_STEP_DP)

    /**
     * Snaps a dragged height to the resize grid anchored at [WidgetHeightBounds.minDp], so the
     * widget settles on the same heights the stepper reaches instead of arbitrary pixel values.
     * The bounds themselves always win, even when the maximum is off-grid.
     */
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
