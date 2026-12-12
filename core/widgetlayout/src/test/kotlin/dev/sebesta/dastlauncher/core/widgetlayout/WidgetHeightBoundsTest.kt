package dev.sebesta.dastlauncher.core.widgetlayout

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class WidgetHeightBoundsTest {
    @Test
    fun usesFloorOf64AndSeventyPercentOfTheSafeWindow() {
        val bounds = WidgetHeightBounds.forProvider(safeWindowHeightDp = SAFE_WINDOW_DP)

        assertEquals(WidgetHeightMetrics.FLOOR_HEIGHT_DP, bounds.minDp)
        assertEquals(SAFE_WINDOW_DP * WidgetHeightMetrics.MAX_WINDOW_PERCENT / 100, bounds.maxDp)
    }

    @Test
    fun respectsProviderResizeLimits() {
        val raisedFloor = WidgetHeightBounds.forProvider(
            safeWindowHeightDp = SAFE_WINDOW_DP,
            minResizeHeightDp = RAISED_MIN_DP,
        )
        val cappedMax = WidgetHeightBounds.forProvider(
            safeWindowHeightDp = SAFE_WINDOW_DP,
            maxResizeHeightDp = PROVIDER_MAX_DP,
        )

        assertEquals(RAISED_MIN_DP, raisedFloor.minDp)
        assertEquals(PROVIDER_MAX_DP, cappedMax.maxDp)
    }

    @Test
    fun ignoresAZeroMaxResizeHeight() {
        val bounds = WidgetHeightBounds.forProvider(
            safeWindowHeightDp = SAFE_WINDOW_DP,
            maxResizeHeightDp = 0,
        )

        assertEquals(SAFE_WINDOW_DP * WidgetHeightMetrics.MAX_WINDOW_PERCENT / 100, bounds.maxDp)
    }

    @Test
    fun rejectsANonPositiveWindow() {
        assertThrows(IllegalArgumentException::class.java) {
            WidgetHeightBounds.forProvider(safeWindowHeightDp = 0)
        }
    }
}

private const val SAFE_WINDOW_DP = 800
private const val RAISED_MIN_DP = 96
private const val PROVIDER_MAX_DP = 200
