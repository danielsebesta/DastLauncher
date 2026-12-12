package dev.sebesta.dastlauncher.feature.home.rail

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TickGateTest {
    @Test
    fun oneTickPerChangeOfEntryAndNoneForARepeat() {
        val gate = TickGate()

        assertTrue(gate.accept(3))
        assertFalse(gate.accept(3))
        assertTrue(gate.accept(4))
        assertTrue(gate.accept(3))
    }

    @Test
    fun resetLetsTheSameEntryTickAgainOnTheNextTouch() {
        val gate = TickGate()
        gate.accept(3)

        gate.reset()

        assertTrue(gate.accept(3))
    }
}
