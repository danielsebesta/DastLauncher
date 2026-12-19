package dev.sebesta.dastlauncher.data.widgets

data class WidgetHeightBounds(
    val minDp: Int,
    val maxDp: Int,
) {
    init {
        require(minDp > 0)
        require(maxDp >= minDp)
    }

    fun clamp(heightDp: Int): Int = heightDp.coerceIn(minDp, maxDp)

    companion object {
        fun forProvider(
            safeWindowHeightDp: Int,
            minResizeHeightDp: Int = 0,
            maxResizeHeightDp: Int = 0,
        ): WidgetHeightBounds {
            require(safeWindowHeightDp > 0)
            val minDp = maxOf(WidgetHeightMetrics.FLOOR_HEIGHT_DP, minResizeHeightDp)
            val windowCap = safeWindowHeightDp * WidgetHeightMetrics.MAX_WINDOW_PERCENT / 100
            val cappedMax = if (maxResizeHeightDp > 0) {
                minOf(windowCap, maxResizeHeightDp)
            } else {
                windowCap
            }
            return WidgetHeightBounds(minDp = minDp, maxDp = maxOf(minDp, cappedMax))
        }
    }
}
