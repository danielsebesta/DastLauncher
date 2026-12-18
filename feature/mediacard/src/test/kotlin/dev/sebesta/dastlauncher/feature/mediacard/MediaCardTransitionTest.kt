package dev.sebesta.dastlauncher.feature.mediacard

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MediaCardTransitionTest {
    @Test
    fun `next travels right and previous travels left`() {
        // The incoming track starts against the travel and the outgoing one leaves towards it, so a next
        // track enters from the left moving right and a previous track enters from the right moving left.
        assertTrue(trackEnterOffsetFraction(TrackChangeDirection.Next) < 0f)
        assertTrue(trackExitOffsetFraction(TrackChangeDirection.Next) > 0f)
        assertTrue(trackEnterOffsetFraction(TrackChangeDirection.Previous) > 0f)
        assertTrue(trackExitOffsetFraction(TrackChangeDirection.Previous) < 0f)
        assertEquals(
            -trackEnterOffsetFraction(TrackChangeDirection.Next),
            trackExitOffsetFraction(TrackChangeDirection.Next),
            0f,
        )
    }

    @Test
    fun `a finished swipe steers the transition and a short one does not`() {
        assertEquals(TrackChangeDirection.Next, trackChangeDirection(MediaSwipeAction.Next))
        assertEquals(TrackChangeDirection.Previous, trackChangeDirection(MediaSwipeAction.Previous))
        assertNull(trackChangeDirection(MediaSwipeAction.None))
    }

    @Test
    fun `a noted skip is consumed by the change that follows it`() {
        val tracker = TrackDirectionTracker(initialTrackKey = "a")
        tracker.noteSkip(TrackChangeDirection.Previous, nowMs = 1_000L)
        assertEquals(TrackChangeDirection.Previous, tracker.directionFor("b", nowMs = 1_200L))
        // Recomposing the same track keeps the direction, and the next unasked change is a plain next.
        assertEquals(TrackChangeDirection.Previous, tracker.directionFor("b", nowMs = 1_300L))
        assertEquals(TrackChangeDirection.Next, tracker.directionFor("c", nowMs = 5_000L))
    }

    @Test
    fun `a change nobody asked for on the card travels as next`() {
        val tracker = TrackDirectionTracker(initialTrackKey = "a")
        assertEquals(TrackChangeDirection.Next, tracker.directionFor("b", nowMs = 0L))
    }

    @Test
    fun `rapid skipping keeps only the last direction asked for`() {
        val tracker = TrackDirectionTracker(initialTrackKey = "a")
        tracker.noteSkip(TrackChangeDirection.Next, nowMs = 0L)
        tracker.noteSkip(TrackChangeDirection.Next, nowMs = 100L)
        tracker.noteSkip(TrackChangeDirection.Previous, nowMs = 200L)
        assertEquals(TrackChangeDirection.Previous, tracker.directionFor("b", nowMs = 250L))
    }

    @Test
    fun `a stale skip note does not steer a later unrelated change`() {
        val tracker = TrackDirectionTracker(initialTrackKey = "a")
        tracker.noteSkip(TrackChangeDirection.Previous, nowMs = 0L)
        assertEquals(TrackChangeDirection.Next, tracker.directionFor("b", nowMs = 60_000L))
    }

    @Test
    fun `the same song on another player is another track`() {
        val first = trackIdentityKey("Spotify", "Midnight City", "M83")
        val second = trackIdentityKey("Music", "Midnight City", "M83")
        assertTrue(first != second)
        assertEquals(first, trackIdentityKey("Spotify", "Midnight City", "M83"))
    }

    @Test
    fun `the announcement names title and artist and is never empty`() {
        assertEquals("Midnight City, M83", trackAnnouncementLabel("Midnight City", "M83", "Music"))
        assertEquals("Midnight City", trackAnnouncementLabel("Midnight City", "", "Music"))
        assertEquals("M83", trackAnnouncementLabel("", "M83", "Music"))
        assertEquals("Music", trackAnnouncementLabel("", "", "Music"))
    }
}
