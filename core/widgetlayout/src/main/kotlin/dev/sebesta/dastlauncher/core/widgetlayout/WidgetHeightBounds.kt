package dev.sebesta.dastlauncher.core.widgetlayout

/**
 * Effective min and max height in dp for a widget or stack.
 * [minDp] is `max(64, minResizeHeight)`. [maxDp] is 70 % of the safe window height,
 * or that value and `maxResizeHeight` when the latter is greater than zero — whichever is smaller.
 */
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
