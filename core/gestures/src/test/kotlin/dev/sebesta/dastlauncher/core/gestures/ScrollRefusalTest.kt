package dev.sebesta.dastlauncher.core.gestures

import org.junit.Assert.assertEquals
import org.junit.Test

class ScrollRefusalTest {
    @Test
    fun `swipe up is refused when content can scroll up at touch-down`() {
        val recognizer = HomeGestureRecognizer(TestTimings)
        val outcome = recognizer.swipeUp(80f, context = emptySpace(canScrollUp = true))
        assertEquals(GestureOutcome.None, outcome)
    }

    @Test
    fun `swipe down is refused when content can scroll down at touch-down`() {
        val recognizer = HomeGestureRecognizer(TestTimings)
        val outcome = recognizer.swipeDown(80f, context = emptySpace(canScrollDown = true))
        assertEquals(GestureOutcome.None, outcome)
    }

    @Test
    fun `a list that hits its end mid-touch still refuses the binding`() {
        val recognizer = HomeGestureRecognizer(TestTimings)
        // canScrollUp stays true for the whole touch; the caller does not flip it when the list ends.
        val outcome = recognizer.swipeUp(100f, context = emptySpace(canScrollUp = true))
        assertEquals(GestureOutcome.None, outcome)
    }

    @Test
    fun `a fresh touch at the end with no more scroll runs the binding`() {
        val recognizer = HomeGestureRecognizer(TestTimings)
        val outcome = recognizer.swipeUp(80f, context = emptySpace(canScrollUp = false))
        assertEquals(GestureOutcome.Recognized(ConfigurableGesture.SwipeUp), outcome)
    }

    @Test
    fun `can scroll up does not block swipe down`() {
        val recognizer = HomeGestureRecognizer(TestTimings)
        val outcome = recognizer.swipeDown(80f, context = emptySpace(canScrollUp = true))
        assertEquals(GestureOutcome.Recognized(ConfigurableGesture.SwipeDown), outcome)
    }
}
