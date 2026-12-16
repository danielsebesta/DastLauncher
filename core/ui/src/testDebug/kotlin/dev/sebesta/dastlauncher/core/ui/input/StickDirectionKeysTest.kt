package dev.sebesta.dastlauncher.core.ui.input

import android.view.KeyEvent
import org.junit.Assert.assertEquals
import org.junit.Test

/** The left stick and the hat as D-pad presses: a dead zone, the stronger axis, and a held direction that repeats. */
class StickDirectionKeysTest {
    private val stick = StickDirectionKeys(deadZone = 0.5f, firstRepeatMillis = 400, repeatMillis = 100)

    @Test
    fun aStickInsideTheDeadZonePressesNothing() {
        assertEquals(emptyList<Int>(), stick.update(0.3f, -0.4f, nowMillis = 0))
    }

    @Test
    fun pushingIntoADirectionPressesItsKeyOnce() {
        assertEquals(listOf(KeyEvent.KEYCODE_DPAD_RIGHT), stick.update(0.9f, 0.1f, nowMillis = 0))
        assertEquals(emptyList<Int>(), stick.update(0.9f, 0.1f, nowMillis = 50))
    }

    @Test
    fun theStrongerAxisWinsADiagonal() {
        assertEquals(listOf(KeyEvent.KEYCODE_DPAD_UP), stick.update(0.6f, -0.8f, nowMillis = 0))
        stick.update(0f, 0f, nowMillis = 10)
        assertEquals(listOf(KeyEvent.KEYCODE_DPAD_LEFT), stick.update(-0.9f, 0.5f, nowMillis = 20))
        stick.update(0f, 0f, nowMillis = 30)
        assertEquals(listOf(KeyEvent.KEYCODE_DPAD_DOWN), stick.update(0.2f, 0.9f, nowMillis = 40))
    }

    @Test
    fun aHeldDirectionRepeatsAfterTheFirstDelayAndThenAtTheRepeatRate() {
        stick.update(0f, 0.9f, nowMillis = 0)
        assertEquals(emptyList<Int>(), stick.update(0f, 0.9f, nowMillis = 399))
        assertEquals(listOf(KeyEvent.KEYCODE_DPAD_DOWN), stick.update(0f, 0.9f, nowMillis = 400))
        assertEquals(emptyList<Int>(), stick.update(0f, 0.9f, nowMillis = 450))
        assertEquals(listOf(KeyEvent.KEYCODE_DPAD_DOWN), stick.update(0f, 0.9f, nowMillis = 500))
    }

    @Test
    fun returningToCentreOrChangingDirectionStartsOver() {
        stick.update(0f, 0.9f, nowMillis = 0)
        stick.update(0f, 0f, nowMillis = 100)
        assertEquals(listOf(KeyEvent.KEYCODE_DPAD_DOWN), stick.update(0f, 0.9f, nowMillis = 110))
        assertEquals(listOf(KeyEvent.KEYCODE_DPAD_UP), stick.update(0f, -0.9f, nowMillis = 120))
    }

    @Test
    fun resetLetsTheSameDirectionPressAgain() {
        stick.update(0.9f, 0f, nowMillis = 0)
        stick.reset()
        assertEquals(listOf(KeyEvent.KEYCODE_DPAD_RIGHT), stick.update(0.9f, 0f, nowMillis = 10))
    }
}
