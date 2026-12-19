package dev.sebesta.dastlauncher.feature.home.modes

import dev.sebesta.dastlauncher.core.model.ActiveMode
import dev.sebesta.dastlauncher.core.model.LauncherMode
import dev.sebesta.dastlauncher.core.model.ModeActivation
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ModeReturnPositionForgetTest {
    @Test
    fun `held tag rediscovery inside the window is ignored, a later tap is real`() {
        assertTrue(isHeldModeTagRediscovery("aa", 1_000L, "aa", 1_000L))
        assertTrue(isHeldModeTagRediscovery("aa", 1_000L, "aa", 2_499L))
        assertFalse(isHeldModeTagRediscovery("aa", 1_000L, "aa", 2_500L))
        assertFalse(isHeldModeTagRediscovery("aa", 1_000L, "aa", 9_000L))
    }

    @Test
    fun `a different tag or no last tag is never held`() {
        assertFalse(isHeldModeTagRediscovery("aa", 1_000L, "bb", 1_100L))
        assertFalse(isHeldModeTagRediscovery(null, 0L, "aa", 100L))
        assertFalse(isHeldModeTagRediscovery("aa", 1_000L, "aa", 900L))
    }

    private val none = ActiveMode(null, ModeActivation.None)
    private val work = ActiveMode(LauncherMode("work", "Work"), ModeActivation.Schedule)
    private val workPinned = ActiveMode(LauncherMode("work", "Work"), ModeActivation.Manual)
    private val evening = ActiveMode(LauncherMode("evening", "Evening"), ModeActivation.Schedule)

    @Test
    fun `first resolve forgets nothing`() {
        assertFalse(modeChangeForgetsReturnPosition(previous = null, next = none))
        assertFalse(modeChangeForgetsReturnPosition(previous = null, next = work))
    }

    @Test
    fun `mode id change forgets in both directions`() {
        assertTrue(modeChangeForgetsReturnPosition(previous = none, next = work))
        assertTrue(modeChangeForgetsReturnPosition(previous = work, next = none))
        assertTrue(modeChangeForgetsReturnPosition(previous = work, next = evening))
    }

    @Test
    fun `same mode or no mode keeps the remembered position`() {
        assertFalse(modeChangeForgetsReturnPosition(previous = none, next = none))
        assertFalse(modeChangeForgetsReturnPosition(previous = work, next = work))
        // Activation-only change: same rows, only the reason moved.
        assertFalse(modeChangeForgetsReturnPosition(previous = work, next = workPinned))
    }
}
