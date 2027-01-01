package dev.sebesta.dastlauncher.feature.home.modes

import dev.sebesta.dastlauncher.core.model.ActiveMode
import dev.sebesta.dastlauncher.core.model.LauncherMode
import dev.sebesta.dastlauncher.core.model.LauncherModes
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
    fun `turning a manual mode off is leaving it`() {
        assertTrue(manual(detox).isLeftBy(null, thursdayEvening))
    }

    @Test
    fun `picking another mode during a schedule is leaving it`() {
        assertTrue(ActiveMode(work, ModeActivation.Schedule).isLeftBy("detox", thursdayNoon))
    }

    @Test
    fun `no mode leaves a mode even while its schedule is running`() {
        assertTrue(ActiveMode(work, ModeActivation.Schedule).isLeftBy(LauncherModes.NO_MODE, thursdayNoon))
        assertTrue(manual(work).isLeftBy(LauncherModes.NO_MODE, thursdayNoon))
    }

    @Test
    fun `automatic keeps the mode whose schedule is running`() {
        assertFalse(ActiveMode(work, ModeActivation.Schedule).isLeftBy(null, thursdayNoon))
        assertFalse(manual(work).isLeftBy(null, thursdayNoon))
    }

    @Test
    fun `automatic leaves the mode when do not disturb turns another one on`() {
        val all = modes + LauncherMode("quiet", "Quiet", followsDoNotDisturb = true)

        assertTrue(manual(work).isLeftBy(null, thursdayNoon, all = all, doNotDisturbOn = true))
        assertFalse(manual(work).isLeftBy(null, thursdayNoon, all = all))
    }

    @Test
    fun `picking the same mode again does not leave it`() {
        assertFalse(manual(detox).isLeftBy("detox", thursdayEvening))
    }

    @Test
    fun `a mode without hidden apps is left at once`() {
        assertFalse(manual(detox.copy(hidden = emptyList())).isLeftBy(null, thursdayEvening))
        assertFalse(ActiveMode(null, ModeActivation.None).isLeftBy("detox", thursdayEvening))
    }

    private fun ActiveMode.isLeftBy(
        chosenModeId: String?,
        now: LocalDateTime,
        all: List<LauncherMode> = modes,
        doNotDisturbOn: Boolean = false,
    ) = isLeftBy(chosenModeId, all, now, doNotDisturbOn)

    private fun manual(mode: LauncherMode) = ActiveMode(mode, ModeActivation.Manual)
}
