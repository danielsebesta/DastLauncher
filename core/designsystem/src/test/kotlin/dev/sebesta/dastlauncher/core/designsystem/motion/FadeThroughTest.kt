package dev.sebesta.dastlauncher.core.designsystem.motion

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FadeThroughTest {
    private val steps = (0..100).map { it / 100f }

    @Test
    fun `one layer leaves before the other can be read over it`() {
        steps.forEach { assertTrue(minOf(FadeThrough.leaving(it), FadeThrough.arriving(it)) < 0.2f) }
    }

    @Test
    fun `there is always something on the screen`() {
        steps.forEach { assertTrue(maxOf(FadeThrough.leaving(it), FadeThrough.arriving(it)) > 0.1f) }
    }

    @Test
    fun `both ends are clean, also when a spring overshoots`() {
        listOf(-0.05f, 0f).forEach {
            assertEquals(1f, FadeThrough.leaving(it), 0f)
            assertEquals(0f, FadeThrough.arriving(it), 0f)
        }
        listOf(1f, 1.05f).forEach {
            assertEquals(0f, FadeThrough.leaving(it), 0f)
            assertEquals(1f, FadeThrough.arriving(it), 0f)
        }
    }
}
