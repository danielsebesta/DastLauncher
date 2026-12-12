package dev.sebesta.dastlauncher.feature.home.rail

import org.junit.Assert.assertEquals
import org.junit.Test

class GestureExclusionPlannerTest {
    private val strip = PxRect(left = 1000f, top = 500f, right = 1100f, bottom = 1700f)

    @Test
    fun withNoLimitTheWholeStripIsShielded() {
        assertEquals(strip, GestureExclusionPlanner.plan(strip, limit = null))
    }

    @Test
    fun aStripShorterThanTheLimitIsShieldedWhole() {
        assertEquals(strip, GestureExclusionPlanner.plan(strip, limit = 1200f))
        assertEquals(strip, GestureExclusionPlanner.plan(strip, limit = 5000f))
    }

    @Test
    fun aTallerStripIsCutToTheLimitAroundItsCentre() {
        val planned = GestureExclusionPlanner.plan(strip, limit = 400f)

        assertEquals(PxRect(1000f, 900f, 1100f, 1300f), planned)
        assertEquals(400f, planned.height, 0f)
    }

    @Test
    fun theBandNeverLeavesTheStrip() {
        val planned = GestureExclusionPlanner.plan(strip, limit = 1199f)

        assertEquals(1000f, planned.left, 0f)
        assertEquals(1100f, planned.right, 0f)
        assertEquals(true, planned.top >= strip.top)
        assertEquals(true, planned.bottom <= strip.bottom)
    }
}
