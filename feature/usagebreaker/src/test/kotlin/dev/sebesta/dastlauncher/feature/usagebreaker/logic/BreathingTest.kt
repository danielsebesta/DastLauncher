package dev.sebesta.dastlauncher.feature.usagebreaker.logic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

class BreathingTest {
    private val breathing = Breathing(5.seconds)

    @Test
    fun aPauseHoldsWholeBreathsOfAComfortableLength() {
        assertEquals(1.seconds, Breathing(1.seconds).breath)
        assertEquals(5.seconds, Breathing(5.seconds).breath)
        assertEquals(6.seconds, Breathing(12.seconds).breath)
        assertEquals(5.seconds, Breathing(60.seconds).breath)
    }

    @Test
    fun aBreathOpensHoldsAndClosesAndEndsClosed() {
        assertEquals(0f, breathing.opennessAt(Duration.ZERO), 0f)
        assertEquals(0.5f, breathing.opennessAt(1.1.seconds), EPSILON)
        assertEquals(1f, breathing.opennessAt(2.3.seconds), EPSILON)
        assertEquals(0.5f, breathing.opennessAt(3.75.seconds), EPSILON)
        assertEquals(0f, breathing.opennessAt(5.seconds), 0f)
    }

    @Test
    fun theFlowerNeverJumps() {
        val frames = (0..600).map { Breathing(12.seconds).opennessAt((it * 20).milliseconds) }

        assertTrue(frames.zipWithNext().all { (before, after) -> kotlin.math.abs(after - before) < 0.02f })
    }

    @Test
    fun theWordsFollowTheBreath() {
        assertEquals(BreathPhase.Inhale, breathing.phaseAt(2.4.seconds))
        assertEquals(BreathPhase.Exhale, breathing.phaseAt(2.6.seconds))
        assertEquals(BreathPhase.Exhale, breathing.phaseAt(5.seconds))
        assertEquals(BreathPhase.Inhale, Breathing(10.seconds).phaseAt(5.5.seconds))
    }

    @Test
    fun tapsQuickenAndGrowWithTheInhaleAndFadeWithTheExhale() {
        val (inhale, exhale) = breathing.taps().partition { it.at < 2.5.seconds }
        val inhaleGaps = inhale.zipWithNext { before, after -> after.at - before.at }
        val exhaleGaps = exhale.zipWithNext { before, after -> after.at - before.at }

        assertTrue(inhaleGaps.zipWithNext().all { (before, after) -> after < before })
        assertEquals(inhale.sortedBy { it.strength }, inhale)
        assertEquals(TapStrength.entries.toSet(), inhale.map { it.strength }.toSet())
        assertTrue(exhaleGaps.zipWithNext().all { (before, after) -> after > before })
        assertEquals(setOf(TapStrength.Soft), exhale.map { it.strength }.toSet())
    }

    private companion object {
        const val EPSILON = 0.01f
    }
}
