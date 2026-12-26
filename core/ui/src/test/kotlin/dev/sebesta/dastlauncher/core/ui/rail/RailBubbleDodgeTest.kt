package dev.sebesta.dastlauncher.core.ui.rail

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RailBubbleDodgeTest {
    private val dodge = RailBubbleDodge()
    private val engage = RailBubbleDodge.engageDistance(PEAK, GAP, BUBBLE)
    private val disengage = RailBubbleDodge.disengageDistance(PEAK, GAP)

    private fun moveTo(edge: Float) = dodge.update(edge, PEAK, GAP, BUBBLE)

    @Test
    fun theEngageThresholdSitsOneBubbleBeyondTheDisengageThreshold() {
        assertEquals(BUBBLE, engage - disengage, 0f)
        assertFalse(moveTo(engage - 1f))
        assertTrue(moveTo(engage))
        assertTrue(dodge.dodging)
    }

    @Test
    fun itStaysDodgedUntilTheFingerComesBackToTheGap() {
        moveTo(engage)

        assertFalse(moveTo(disengage + 1f))
        assertTrue(dodge.dodging)
        assertTrue(moveTo(disengage))
        assertFalse(dodge.dodging)
    }

    @Test
    fun aTremblingFingerChangesSideOnce() {
        val changes = listOf(engage, engage - 4f, engage + 3f, engage - 6f, engage).count(::moveTo)

        assertEquals(1, changes)
    }

    @Test
    fun resetAndUnknownDistancesLeaveItAhead() {
        moveTo(engage)
        dodge.reset()

        assertFalse(dodge.dodging)
        assertFalse(moveTo(Float.NaN))
    }

    private companion object {
        const val PEAK = 134f
        const val GAP = 11f
        const val BUBBLE = 40f
    }
}
