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
    }

    @Test
    fun tickingCountsDownAndFinishesAtTheEnd() {
        countdown.tick(2.seconds)
        assertEquals(3.seconds, countdown.remaining)
        assertEquals(3, countdown.remainingSeconds)
        assertEquals(0.4f, countdown.progress)

        countdown.tick(3.seconds)
        assertEquals(DURATION_ZERO, countdown.remaining)
        assertEquals(0, countdown.remainingSeconds)
        assertEquals(1f, countdown.progress)
        assertTrue(countdown.isFinished)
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
    }
}
