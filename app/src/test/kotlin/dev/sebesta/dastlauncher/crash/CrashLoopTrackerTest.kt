package dev.sebesta.dastlauncher.crash

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class CrashLoopTrackerTest {
    @get:Rule
    val folder = TemporaryFolder()

    @Test
    fun opensRecoveryOnSecondCrashWithinWindowAndRespectsCooldown() {
        val tracker = CrashLoopTracker(folder.newFolder("crash"))

        assertFalse(tracker.recordCrash(10_000L, "report-1"))
        assertTrue(tracker.recordCrash(20_000L, "report-2"))
        tracker.markShown(20_000L)
        assertEquals("report-2", tracker.readReport())
        assertFalse(tracker.recordCrash(22_000L, "report-3"))
        assertTrue(tracker.recordCrash(26_000L, "report-4"))
    }

    @Test
    fun ignoresCrashOutsideWindowAndClearsHistory() {
        val tracker = CrashLoopTracker(folder.newFolder("crash"))

        assertFalse(tracker.recordCrash(1_000L, "old"))
        assertFalse(tracker.recordCrash(70_000L, "fresh-1"))
        assertTrue(tracker.recordCrash(75_000L, "fresh-2"))

        tracker.clearHistory()
        assertFalse(tracker.recordCrash(82_000L, "after-clear"))
    }
}
