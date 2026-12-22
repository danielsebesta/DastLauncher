package dev.sebesta.dastlauncher.feature.home.rail

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SpringTrackerTest {
    private val spring = SpringTracker()

    private fun step(target: Float) = spring.advance(target, FRAME, dampingRatio = 0.6f, stiffness = 800f)

    @Test
    fun itOvershootsALittleAndSettlesOnTheTarget() {
        var highest = 0f
        var frames = 0
        while (!step(100f)) {
            highest = maxOf(highest, spring.value)
            frames++
            assertTrue("never settled", frames < 120)
        }

        assertEquals(100f, spring.value, 0f)
        assertTrue(highest in 102f..120f)
    }

    @Test
    fun aMovingTargetKeepsTheSpeed() {
        repeat(4) { step(100f) }
        val speed = spring.velocity

        step(200f)

        assertTrue(spring.velocity > speed)
    }

    @Test
    fun theStepLengthDoesNotChangeThePath() {
        repeat(6) { step(100f) }
        val fine = spring.value
        spring.snapTo(0f)

        spring.advance(100f, FRAME * 6, dampingRatio = 0.6f, stiffness = 800f)

        assertEquals(fine, spring.value, 0.01f)
    }

    private companion object {
        const val FRAME = 1f / 120f
    }
}
