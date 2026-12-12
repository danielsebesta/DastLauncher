package dev.sebesta.dastlauncher.feature.usagebreaker.logic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

class BreakerCountdownTest {
    private val countdown = BreakerCountdown(duration = 5.seconds)

    @Test
    fun startsRunningWithEverythingLeft() {
        assertEquals(5.seconds, countdown.remaining)
        assertEquals(5, countdown.remainingSeconds)
        assertEquals(0f, countdown.progress)
        assertFalse(countdown.isFinished)
        assertFalse(countdown.canOpenAnyway)
        assertEquals(BreathPhase.Inhale, countdown.breathPhase)
    }

    @Test
    fun tickingCountsDownAndFinishesAtTheEnd() {
        countdown.tick(2.seconds)
        assertEquals(3.seconds, countdown.remaining)
        assertEquals(3, countdown.remainingSeconds)
        assertEquals(0.4f, countdown.progress)
        assertFalse(countdown.canOpenAnyway)

        countdown.tick(3.seconds)
        assertEquals(DURATION_ZERO, countdown.remaining)
        assertEquals(0, countdown.remainingSeconds)
        assertEquals(1f, countdown.progress)
        assertTrue(countdown.isFinished)
        assertTrue(countdown.canOpenAnyway)
    }

    @Test
    fun tickingPastTheEndStopsAtTheEnd() {
        countdown.tick(DURATION_LONG)
        assertEquals(5.seconds, countdown.elapsed)
        assertTrue(countdown.isFinished)
    }

    @Test
    fun partialLastSecondStillShowsOneSecond() {
        countdown.tick(4900.milliseconds)
        assertEquals(1, countdown.remainingSeconds)
        assertFalse(countdown.isFinished)
    }

    @Test
    fun resetStartsAgain() {
        countdown.tick(5.seconds)
        countdown.reset()
        assertEquals(5, countdown.remainingSeconds)
        assertFalse(countdown.isFinished)
    }

    @Test
    fun breathPhaseAlternatesEveryHalfCycle() {
        countdown.tick(1999.milliseconds)
        assertEquals(BreathPhase.Inhale, countdown.breathPhase)
        countdown.tick(1.milliseconds)
        assertEquals(BreathPhase.Exhale, countdown.breathPhase)
        countdown.tick(2.seconds)
        assertEquals(BreathPhase.Inhale, countdown.breathPhase)
    }

    @Test
    fun breathingGrowsThenShrinksAndStaysStillUnderReducedMotion() {
        assertEquals(1f, countdown.breathScale(reducedMotion = false), EPSILON)
        countdown.tick(1.seconds)
        assertTrue(countdown.breathScale(reducedMotion = false) > 1f)
        countdown.tick(2.seconds)
        assertEquals(1f, countdown.breathScale(reducedMotion = true), EPSILON)
    }

    @Test(expected = IllegalArgumentException::class)
    fun zeroDurationIsRejected() {
        BreakerCountdown(duration = Duration.ZERO)
    }

    @Test(expected = IllegalArgumentException::class)
    fun negativeTickIsRejected() {
        countdown.tick((-1).seconds)
    }

    private companion object {
        val DURATION_ZERO: Duration = 0.seconds
        val DURATION_LONG: Duration = 60.seconds
        const val EPSILON = 0.001f
    }
}
