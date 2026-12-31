package dev.sebesta.dastlauncher.feature.home.modes

import dev.sebesta.dastlauncher.core.model.ActiveMode
import dev.sebesta.dastlauncher.core.model.LauncherMode
import dev.sebesta.dastlauncher.core.model.ModeActivation
import dev.sebesta.dastlauncher.core.model.ModeEntry
import dev.sebesta.dastlauncher.core.model.ModeSchedule
import dev.sebesta.dastlauncher.core.model.ProfileKind
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDateTime

class LeavingModeTest {
    private val hidden = listOf(ModeEntry("com.example.video", "Main", ProfileKind.Personal))
    private val detox = LauncherMode("detox", "Detox", hidden = hidden)
    private val work = LauncherMode("work", "Work", hidden = hidden, schedule = ModeSchedule(setOf(4), 9 * 60, 17 * 60))
    private val modes = listOf(detox, work)
    private val thursdayEvening = LocalDateTime.of(2026, 12, 31, 20, 0)
    private val thursdayNoon = LocalDateTime.of(2026, 12, 31, 12, 0)

    @Test
    fun `turning a timed mode off is leaving it early`() {
        assertTrue(timed(detox).isLeftEarlyBy(null, modes, END, thursdayEvening))
    }

    @Test
    fun `picking another mode during a schedule is leaving it early`() {
        assertTrue(ActiveMode(work, ModeActivation.Schedule).isLeftEarlyBy("detox", modes, END, thursdayNoon))
    }

    @Test
    fun `automatic keeps the mode whose schedule is running`() {
        assertFalse(ActiveMode(work, ModeActivation.Schedule).isLeftEarlyBy(null, modes, END, thursdayNoon))
        assertFalse(timed(work).isLeftEarlyBy(null, modes, END, thursdayNoon))
    }

    @Test
    fun `picking the same mode again does not leave it`() {
        assertFalse(timed(detox).isLeftEarlyBy("detox", modes, END, thursdayEvening))
    }

    @Test
    fun `a mode without an end or without hidden apps is left at once`() {
        assertFalse(timed(detox).isLeftEarlyBy(null, modes, null, thursdayEvening))
        assertFalse(timed(detox.copy(hidden = emptyList())).isLeftEarlyBy(null, modes, END, thursdayEvening))
        assertFalse(ActiveMode(null, ModeActivation.None).isLeftEarlyBy("detox", modes, null, thursdayEvening))
    }

    private fun timed(mode: LauncherMode) = ActiveMode(mode, ModeActivation.Manual)

    private companion object {
        const val END = 1_798_740_000_000L
    }
}
