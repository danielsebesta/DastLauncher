package dev.sebesta.dastlauncher.feature.settings

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ThemeRevealStateMachineTest {
    @Test
    fun playsSweepThenFadeThenIdle() {
        val machine = ThemeRevealStateMachine()
        assertEquals(ThemeRevealPhase.Idle, machine.phase)

        assertTrue(machine.start(reducedMotion = false))
        assertEquals(ThemeRevealPhase.Sweeping, machine.phase)

        machine.sweepFinished()
        assertEquals(ThemeRevealPhase.Fading, machine.phase)

        machine.fadeFinished()
        assertEquals(ThemeRevealPhase.Idle, machine.phase)
    }

    @Test
    fun reducedMotionSkipsTheReveal() {
        val machine = ThemeRevealStateMachine()

        assertFalse(machine.start(reducedMotion = true))
        assertEquals(ThemeRevealPhase.Idle, machine.phase)
    }

    @Test
    fun callbacksOutsideTheirPhaseAreIgnored() {
        val machine = ThemeRevealStateMachine()

        machine.sweepFinished()
        machine.fadeFinished()
        assertEquals(ThemeRevealPhase.Idle, machine.phase)

        machine.start(reducedMotion = false)
        machine.fadeFinished()
        assertEquals(ThemeRevealPhase.Sweeping, machine.phase)

        machine.sweepFinished()
        machine.sweepFinished()
        assertEquals(ThemeRevealPhase.Fading, machine.phase)
    }

    @Test
    fun aNewApplyRestartsFromAnywhere() {
        val machine = ThemeRevealStateMachine()
        machine.start(reducedMotion = false)
        machine.sweepFinished()

        assertTrue(machine.start(reducedMotion = false))
        assertEquals(ThemeRevealPhase.Sweeping, machine.phase)
    }
}
