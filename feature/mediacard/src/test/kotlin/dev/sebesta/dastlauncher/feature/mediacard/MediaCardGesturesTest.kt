package dev.sebesta.dastlauncher.feature.mediacard

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MediaCardGesturesTest {
    @Test
    fun `a swipe past a third of the card dismisses it in either direction`() {
        assertTrue(mediaSwipeDismisses(offsetPx = 36f, widthPx = 100f))
        assertTrue(mediaSwipeDismisses(offsetPx = -36f, widthPx = 100f))
    }

    @Test
    fun `a shorter swipe springs back`() {
        assertFalse(mediaSwipeDismisses(offsetPx = 34f, widthPx = 100f))
        assertFalse(mediaSwipeDismisses(offsetPx = 0f, widthPx = 100f))
    }

    @Test
    fun `an unmeasured card never dismisses`() {
        assertFalse(mediaSwipeDismisses(offsetPx = 500f, widthPx = 0f))
    }

    @Test
    fun `the card fades as it travels and is gone at its own width`() {
        assertEquals(1f, mediaSwipeAlpha(offsetPx = 0f, widthPx = 100f), 0f)
        assertEquals(0.5f, mediaSwipeAlpha(offsetPx = -50f, widthPx = 100f), 0.0001f)
        assertEquals(0f, mediaSwipeAlpha(offsetPx = 150f, widthPx = 100f), 0f)
    }
}
