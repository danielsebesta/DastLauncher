package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.MonotonicFrameClock
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.plus
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ListCloseFadeTest {
    private val test = TestScope()
    private val clock = object : MonotonicFrameClock {
        override suspend fun <R> withFrameNanos(onFrame: (frameTimeNanos: Long) -> R): R {
            delay(FRAME_MILLIS)
            return onFrame(test.testScheduler.currentTime * NANOS_PER_MILLI)
        }
    }
    private val fade = ListCloseFade(test + clock)
    private val motion = ListCloseMotion(
        effects = tween(durationMillis = 100, easing = LinearEasing),
        spatial = tween(durationMillis = 1000, easing = LinearEasing),
        distance = 32f,
    )

    @Test
    fun theFavouritesTakeOverWhenTheFadeEndsWithoutWaitingForTheSlide() {
        var closed = false

        fade.start(motion) { closed = true }
        test.advanceTimeBy(200)
        test.runCurrent()

        assertTrue(closed)
        assertFalse(fade.closing)
        assertTrue(fade.alpha.value > 0f)
    }

    @Test
    fun theReturnEndsFullyOpaqueAndInPlace() {
        fade.start(motion) {}
        test.advanceTimeBy(1500)
        test.runCurrent()

        assertEquals(1f, fade.alpha.value, 0f)
        assertEquals(0f, fade.shift.value, 0f)
    }

    @Test
    fun theHeaderComesInWithTheFavouritesAndNotWithTheListThatLeaves() {
        fade.start(motion) {}
        test.advanceTimeBy(50)
        assertTrue(fade.shift.value > 0f)
        assertEquals(0f, fade.arrivalShift, 0f)

        test.advanceTimeBy(250)
        assertTrue(fade.arrivalShift < 0f)
        assertEquals(fade.shift.value, fade.arrivalShift, 0f)
    }

    private companion object {
        const val FRAME_MILLIS = 16L
        const val NANOS_PER_MILLI = 1_000_000L
    }
}
