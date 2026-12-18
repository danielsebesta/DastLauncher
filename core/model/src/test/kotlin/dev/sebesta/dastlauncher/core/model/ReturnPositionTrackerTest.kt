package dev.sebesta.dastlauncher.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ReturnPositionTrackerTest {
    private fun position(
        appKey: String = "com.example.app",
        surface: LaunchSurface = LaunchSurface.List,
        launchedAtElapsedMs: Long = 1_000,
    ) = ReturnPosition(
        appKey = appKey,
        surface = surface,
        section = "M",
        itemIndex = 42,
        scrollOffsetPx = 128,
        launchedAtElapsedMs = launchedAtElapsedMs,
    )

    @Test
    fun `return inside thirty seconds restores the exact row`() {
        val tracker = ReturnPositionTracker()
        tracker.onLaunch(position())
        val restored = tracker.onReturn(LaunchSurface.List, nowElapsedMs = 1_000 + 29_999)
        assertEquals("com.example.app", restored?.appKey)
        assertEquals(42, restored?.itemIndex)
        assertEquals(128, restored?.scrollOffsetPx)
    }

    @Test
    fun `return after thirty seconds forgets the position`() {
        val tracker = ReturnPositionTracker()
        tracker.onLaunch(position())
        assertNull(tracker.onReturn(LaunchSurface.List, nowElapsedMs = 1_000 + 30_001))
    }

    @Test
    fun `a restored position is consumed and does not restore twice`() {
        val tracker = ReturnPositionTracker()
        tracker.onLaunch(position())
        tracker.onReturn(LaunchSurface.List, nowElapsedMs = 2_000)
        assertNull(tracker.onReturn(LaunchSurface.List, nowElapsedMs = 3_000))
    }

    @Test
    fun `another launch from the same surface replaces the remembered app`() {
        val tracker = ReturnPositionTracker()
        tracker.onLaunch(position(appKey = "com.example.first"))
        tracker.onLaunch(position(appKey = "com.example.second", launchedAtElapsedMs = 5_000))
        assertEquals(
            "com.example.second",
            tracker.onReturn(LaunchSurface.List, nowElapsedMs = 6_000)?.appKey,
        )
    }

    @Test
    fun `surfaces remember independently`() {
        val tracker = ReturnPositionTracker()
        tracker.onLaunch(position(appKey = "com.example.list", surface = LaunchSurface.List))
        tracker.onLaunch(position(appKey = "com.example.search", surface = LaunchSurface.Search))
        assertEquals(
            "com.example.search",
            tracker.onReturn(LaunchSurface.Search, nowElapsedMs = 2_000)?.appKey,
        )
        assertEquals(
            "com.example.list",
            tracker.onReturn(LaunchSurface.List, nowElapsedMs = 2_000)?.appKey,
        )
    }

    @Test
    fun `invalidate forgets everything`() {
        val tracker = ReturnPositionTracker()
        tracker.onLaunch(position())
        tracker.invalidate()
        assertNull(tracker.onReturn(LaunchSurface.List, nowElapsedMs = 2_000))
    }

    @Test
    fun `a zero window records nothing`() {
        val tracker = ReturnPositionTracker(windowMs = 0)
        tracker.onLaunch(position())
        assertNull(tracker.onReturn(LaunchSurface.List, nowElapsedMs = 1_000))
    }
}
