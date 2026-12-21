package dev.sebesta.dastlauncher.core.designsystem.motion

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RubberBandTest {
    @Test
    fun `no pull gives no stretch`() {
        assertEquals(0f, rubberBand(0f, LIMIT), 0f)
    }

    @Test
    fun `the stretch grows with the pull but never reaches the limit`() {
        val pulls = listOf(10f, 50f, 100f, 400f, 4_000f)
        val stretches = pulls.map { rubberBand(it, LIMIT) }
        stretches.zipWithNext().forEach { (shorter, longer) -> assertTrue(longer > shorter) }
        assertTrue(stretches.all { it < LIMIT + EPSILON })
        assertTrue(stretches.first() < pulls.first())
    }

    @Test
    fun `the stretch follows the direction of the pull`() {
        assertEquals(-rubberBand(80f, LIMIT), rubberBand(-80f, LIMIT), EPSILON)
    }

    @Test
    fun `a zero limit means no stretch`() {
        assertEquals(0f, rubberBand(120f, 0f), 0f)
    }

    private companion object {
        const val LIMIT = 100f
        const val EPSILON = 0.001f
    }
}
