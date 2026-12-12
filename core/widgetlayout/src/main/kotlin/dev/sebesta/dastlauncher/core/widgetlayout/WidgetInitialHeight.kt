package dev.sebesta.dastlauncher.core.widgetlayout

/**
 * Initial height from provider size hints, clamped to [bounds].
 * Uses `targetCellHeight × 72 dp` when that cell count is non-zero, otherwise `minHeight` dp.
 */
object WidgetInitialHeight {
    fun of(
        targetCellHeight: Int,
        minHeightDp: Int,
        bounds: WidgetHeightBounds,
    ): Int {
        val raw = if (targetCellHeight > 0) {
            targetCellHeight * WidgetHeightMetrics.CELL_HEIGHT_DP
        } else {
            minHeightDp
        }
        return bounds.clamp(raw)
    }
}
