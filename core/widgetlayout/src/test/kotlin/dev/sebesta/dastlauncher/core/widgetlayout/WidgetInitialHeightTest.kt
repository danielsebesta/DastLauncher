package dev.sebesta.dastlauncher.core.widgetlayout

import org.junit.Assert.assertEquals
import org.junit.Test

class WidgetInitialHeightTest {
    @Test
    fun prefersTargetCellHeightTimes72Dp() {
        val bounds = WidgetHeightBounds(minDp = 64, maxDp = 500)

        assertEquals(
            2 * WidgetHeightMetrics.CELL_HEIGHT_DP,
            WidgetInitialHeight.of(targetCellHeight = 2, minHeightDp = 40, bounds = bounds),
        )
        assertEquals(
            100,
            WidgetInitialHeight.of(targetCellHeight = 0, minHeightDp = 100, bounds = bounds),
        )
    }

    @Test
    fun clampsToTheEffectiveBounds() {
        val bounds = WidgetHeightBounds(minDp = 64, maxDp = 200)

        assertEquals(64, WidgetInitialHeight.of(targetCellHeight = 0, minHeightDp = 10, bounds = bounds))
        assertEquals(200, WidgetInitialHeight.of(targetCellHeight = 5, minHeightDp = 40, bounds = bounds))
    }
}
