package dev.sebesta.dastlauncher.core.widgetlayout

import org.junit.Assert.assertEquals
import org.junit.Test

class WidgetHeightResizeTest {
    @Test
    fun stepsBy16DpAndStopsAtTheBounds() {
        val bounds = WidgetHeightBounds(minDp = 64, maxDp = 200)

        assertEquals(112, WidgetHeightResize.step(currentDp = 96, deltaSteps = 1, bounds = bounds))
        assertEquals(80, WidgetHeightResize.step(currentDp = 96, deltaSteps = -1, bounds = bounds))
        assertEquals(64, WidgetHeightResize.step(currentDp = 64, deltaSteps = -1, bounds = bounds))
        assertEquals(200, WidgetHeightResize.step(currentDp = 200, deltaSteps = 1, bounds = bounds))
    }
}
