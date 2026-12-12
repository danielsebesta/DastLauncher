package dev.sebesta.dastlauncher.core.gestures

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class VerticalSwipeThresholdTest {
    private val recognizer = HomeGestureRecognizer(TestTimings)

    @Test
    fun `seventy one dp does nothing`() {
        assertEquals(GestureOutcome.None, recognizer.swipeUp(71f))
    }

    @Test
    fun `seventy three dp runs swipe up on release`() {
        assertEquals(
            GestureOutcome.Recognized(ConfigurableGesture.SwipeUp),
            recognizer.swipeUp(73f),
        )
    }

    @Test
    fun `thirty dp at eleven hundred dp per second runs`() {
        assertEquals(
            GestureOutcome.Recognized(ConfigurableGesture.SwipeUp),
            recognizer.swipeUp(30f, releaseSpeedDpPerS = 1100f),
        )
    }

    @Test
    fun `crossing the mark then returning before release does nothing`() {
        recognizer.onDown(40f, 200f, 0L, emptySpace())
        recognizer.onMove(40f, 200f - 80f, 40L)
        recognizer.onMove(40f, 200f - 40f, 80L)
        val outcome = recognizer.onUp(40f, 200f - 40f, 100L, 0f, -1200f)
        assertEquals(GestureOutcome.None, outcome)
    }

    @Test
    fun `swipe down uses the same distance rule`() {
        assertEquals(GestureOutcome.None, recognizer.swipeDown(71f))
        assertEquals(
            GestureOutcome.Recognized(ConfigurableGesture.SwipeDown),
            recognizer.swipeDown(73f),
        )
    }

    @Test
    fun `crossing seventy two dp arms a haptic threshold`() {
        recognizer.onDown(40f, 200f, 0L, emptySpace())
        val feedback = recognizer.onMove(40f, 200f - 73f, 50L)
        assertEquals(GestureFeedback.ThresholdArmed(ConfigurableGesture.SwipeUp), feedback)
    }

    @Test
    fun `system cancel runs nothing`() {
        recognizer.onDown(40f, 200f, 0L, emptySpace())
        recognizer.onMove(40f, 100f, 50L)
        assertEquals(GestureOutcome.None, recognizer.onCancel())
    }

    @Test
    fun `rail strip widget drag and system region never recognise a swipe`() {
        listOf(TouchOrigin.RailStrip, TouchOrigin.WidgetDrag, TouchOrigin.SystemGestureRegion).forEach { origin ->
            val local = HomeGestureRecognizer(TestTimings)
            val outcome = local.swipeUp(
                80f,
                context = GestureTouchContext(origin = origin),
            )
            assertEquals("origin $origin", GestureOutcome.None, outcome)
        }
    }

    @Test
    fun `sideways travel on empty space is not a binding`() {
        recognizer.onDown(40f, 200f, 0L, emptySpace())
        recognizer.onMove(40f + 80f, 200f, 50L)
        val outcome = recognizer.onUp(40f + 80f, 200f, 100L, 1200f, 0f)
        assertEquals(GestureOutcome.None, outcome)
    }

    @Test
    fun `axis must be vertical by more than twice the horizontal travel`() {
        recognizer.onDown(40f, 200f, 0L, emptySpace())
        // 80 up and 50 sideways: vertical is not more than twice horizontal.
        recognizer.onMove(40f + 50f, 200f - 80f, 50L)
        val outcome = recognizer.onUp(40f + 50f, 200f - 80f, 100L, 0f, -500f)
        assertEquals(GestureOutcome.None, outcome)
        assertTrue(80f <= 50f * GestureThresholds.AXIS_DOMINANCE_RATIO)
    }
}
