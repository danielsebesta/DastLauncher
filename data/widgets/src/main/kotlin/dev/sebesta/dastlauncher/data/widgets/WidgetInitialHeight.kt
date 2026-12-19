package dev.sebesta.dastlauncher.data.widgets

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
