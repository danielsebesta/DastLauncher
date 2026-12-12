package dev.sebesta.dastlauncher.core.gestures

import org.junit.Assert.assertEquals
import org.junit.Test

class LongPressTest {
    private val recognizer = HomeGestureRecognizer(TestTimings)

    @Test
    fun `long-press fires once while the finger is still down`() {
        recognizer.onDown(40f, 200f, 0L, emptySpace())
        val feedback = recognizer.onTick(TestTimings.longPressTimeoutMs)
        assertEquals(GestureFeedback.LongPressRecognized, feedback)
        assertEquals(GestureOutcome.None, recognizer.onUp(40f, 200f, 500L, 0f, 0f))
    }

    @Test
    fun `movement past the touch slop cancels long-press`() {
        recognizer.onDown(40f, 200f, 0L, emptySpace())
        recognizer.onMove(40f + 20f, 200f, 50L)
        val feedback = recognizer.onTick(TestTimings.longPressTimeoutMs)
        assertEquals(GestureFeedback.None, feedback)
    }

    @Test
    fun `lifting before the timeout is a tap not a long-press`() {
        recognizer.onDown(40f, 200f, 0L, emptySpace())
        assertEquals(GestureOutcome.None, recognizer.onUp(40f, 200f, 100L, 0f, 0f))
    }
}
