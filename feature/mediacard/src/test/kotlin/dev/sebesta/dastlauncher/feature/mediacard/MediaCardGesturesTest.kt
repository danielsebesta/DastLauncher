package dev.sebesta.dastlauncher.feature.mediacard

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MediaCardGesturesTest {
    @Test
    fun `swipe left past the threshold skips to the next track`() {
        assertEquals(MediaSwipeAction.Next, mediaSwipeAction(offsetPx = -120f, thresholdPx = 72f))
    }

    @Test
    fun `swipe right past the threshold goes to the previous track`() {
        assertEquals(MediaSwipeAction.Previous, mediaSwipeAction(offsetPx = 120f, thresholdPx = 72f))
    }

    @Test
    fun `swipe below the threshold does nothing`() {
        assertEquals(MediaSwipeAction.None, mediaSwipeAction(offsetPx = -40f, thresholdPx = 72f))
        assertEquals(MediaSwipeAction.None, mediaSwipeAction(offsetPx = 40f, thresholdPx = 72f))
    }

    @Test
    fun `cancelled swipe reported as zero does nothing`() {
        assertEquals(MediaSwipeAction.None, mediaSwipeAction(offsetPx = 0f, thresholdPx = 72f))
    }

    @Test
    fun `swipe progress is capped at the threshold`() {
        assertTrue(mediaSwipeProgress(offsetPx = -200f, thresholdPx = 72f) == -1f)
        assertTrue(mediaSwipeProgress(offsetPx = 36f, thresholdPx = 72f) == 0.5f)
    }
}
