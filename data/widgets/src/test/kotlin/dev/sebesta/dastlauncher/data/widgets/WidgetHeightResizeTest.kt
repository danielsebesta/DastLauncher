package dev.sebesta.dastlauncher.data.widgets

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

    @Test
    fun snapsDraggedHeightToTheStepperGrid() {
        val bounds = WidgetHeightBounds(minDp = 64, maxDp = 200)

        assertEquals(96, WidgetHeightResize.snap(heightDp = 101, bounds = bounds))
        assertEquals(112, WidgetHeightResize.snap(heightDp = 105, bounds = bounds))
        assertEquals(64, WidgetHeightResize.snap(heightDp = 20, bounds = bounds))
        assertEquals(200, WidgetHeightResize.snap(heightDp = 400, bounds = bounds))
    }

    @Test
    fun snapKeepsAnOffGridMaximum() {
        val bounds = WidgetHeightBounds(minDp = 64, maxDp = 197)

        assertEquals(197, WidgetHeightResize.snap(heightDp = 197, bounds = bounds))
        assertEquals(192, WidgetHeightResize.snap(heightDp = 190, bounds = bounds))
    }
}
