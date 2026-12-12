package dev.sebesta.dastlauncher.core.gestures

import org.junit.Assert.assertEquals
import org.junit.Test

class DoubleTapTest {
    private val recognizer = HomeGestureRecognizer(TestTimings)

    @Test
    fun `two taps on empty space within time and slop recognise double-tap`() {
        tap(x = 40f, y = 200f, downAt = 0L, upAt = 50L)
        val outcome = tap(x = 45f, y = 205f, downAt = 100L, upAt = 150L)
        assertEquals(GestureOutcome.Recognized(ConfigurableGesture.DoubleTap), outcome)
    }

    @Test
    fun `a single tap has no action and is not delayed`() {
        val outcome = tap(x = 40f, y = 200f, downAt = 0L, upAt = 40L)
        assertEquals(GestureOutcome.None, outcome)
    }

    @Test
    fun `a late second tap does not count`() {
        tap(x = 40f, y = 200f, downAt = 0L, upAt = 40L)
        val outcome = tap(x = 40f, y = 200f, downAt = 400L, upAt = 440L)
        assertEquals(GestureOutcome.None, outcome)
    }

    @Test
    fun `a far second tap does not count`() {
        tap(x = 40f, y = 200f, downAt = 0L, upAt = 40L)
        val outcome = tap(x = 40f + 50f, y = 200f, downAt = 100L, upAt = 140L)
        assertEquals(GestureOutcome.None, outcome)
    }

    @Test
    fun `a tap that moves past touch slop is not a double-tap half`() {
        recognizer.onDown(40f, 200f, 0L, emptySpace())
        recognizer.onMove(40f + 20f, 200f, 20L)
        assertEquals(GestureOutcome.None, recognizer.onUp(60f, 200f, 40L, 0f, 0f))
        val second = tap(x = 40f, y = 200f, downAt = 80L, upAt = 120L)
        assertEquals(GestureOutcome.None, second)
    }

    private fun tap(x: Float, y: Float, downAt: Long, upAt: Long): GestureOutcome {
        recognizer.onDown(x, y, downAt, emptySpace())
        return recognizer.onUp(x, y, upAt, 0f, 0f)
    }
}
