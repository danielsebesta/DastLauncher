package dev.sebesta.dastlauncher.core.widgetlayout

/** Height changes in 16 dp steps, clamped to [bounds]. */
object WidgetHeightResize {
    fun step(
        currentDp: Int,
        deltaSteps: Int,
        bounds: WidgetHeightBounds,
    ): Int = bounds.clamp(currentDp + deltaSteps * WidgetHeightMetrics.RESIZE_STEP_DP)
}
