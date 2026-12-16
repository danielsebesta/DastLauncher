package dev.sebesta.dastlauncher.core.ui.input

import androidx.compose.ui.input.key.Key
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** The rail's key steps, shared by home and the widget picker. */
class RailKeysTest {
    @Test
    fun theArrowsAndTheShouldersStepOneEntry() {
        assertEquals(4, RailKeys.target(Key.DirectionUp, current = 5, last = 27))
        assertEquals(6, RailKeys.target(Key.DirectionDown, current = 5, last = 27))
        assertEquals(4, RailKeys.target(Key.ButtonL1, current = 5, last = 27))
        assertEquals(6, RailKeys.target(Key.ButtonR1, current = 5, last = 27))
    }

    @Test
    fun thePageKeysStepFiveAndHomeAndEndGoToTheEnds() {
        assertEquals(0, RailKeys.target(Key.PageUp, current = 3, last = 27))
        assertEquals(15, RailKeys.target(Key.PageDown, current = 10, last = 27))
        assertEquals(0, RailKeys.target(Key.MoveHome, current = 10, last = 27))
        assertEquals(27, RailKeys.target(Key.MoveEnd, current = 10, last = 27))
    }

    @Test
    fun theTargetNeverLeavesTheRail() {
        assertEquals(0, RailKeys.target(Key.DirectionUp, current = 0, last = 27))
        assertEquals(27, RailKeys.target(Key.DirectionDown, current = 27, last = 27))
        assertEquals(0, RailKeys.target(Key.DirectionDown, current = 0, last = -1))
    }

    @Test
    fun otherKeysAreNotRailKeys() {
        assertNull(RailKeys.target(Key.Tab, current = 5, last = 27))
        assertNull(RailKeys.target(Key.DirectionLeft, current = 5, last = 27))
    }
}
