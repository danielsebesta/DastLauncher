package dev.sebesta.dastlauncher.core.ui.swipe

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RowSwipeRuleTest {
    private val slop = 8f
    private val popupDistance = 32f

    @Test
    fun thePopupArmsAtItsDistanceFromTheTouch() {
        val justShort = RowSwipeRule.pull(travel = 31f, slop = slop)
        val reached = RowSwipeRule.pull(travel = 32f, slop = slop)

        assertFalse(RowSwipeRule.popupArmed(justShort, wasArmed = false, popupDistance, slop))
        assertTrue(RowSwipeRule.popupArmed(reached, wasArmed = false, popupDistance, slop))
    }

    @Test
    fun anArmedPopupFoldsOnlyBelowSeventyPercentOfTheDistance() {
        val distance = popupDistance - slop

        assertTrue(RowSwipeRule.popupArmed(distance * 0.71f, wasArmed = true, popupDistance, slop))
        assertFalse(RowSwipeRule.popupArmed(distance * 0.69f, wasArmed = true, popupDistance, slop))
    }

    @Test
    fun thePullStartsAfterTheSlopAndNeverGoesNegative() {
        assertEquals(0f, RowSwipeRule.pull(travel = 4f, slop = slop))
        assertEquals(12f, RowSwipeRule.pull(travel = 20f, slop = slop))
    }

    @Test
    fun aSwipeIsSidewaysOnlyBeyondTheHorizontalBias() {
        assertTrue(RowSwipeRule.isSideways(dx = 16f, dy = 10f))
        assertFalse(RowSwipeRule.isSideways(dx = 15f, dy = 10f))
        assertTrue(RowSwipeRule.isSideways(dx = -16f, dy = -10f))
    }
}
