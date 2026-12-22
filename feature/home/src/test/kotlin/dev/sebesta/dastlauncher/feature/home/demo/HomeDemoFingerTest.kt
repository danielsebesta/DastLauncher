package dev.sebesta.dastlauncher.feature.home.demo

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeDemoFingerTest {
    private fun at(progress: Float) = HomeDemoFinger.position(progress, 340f, 48f, { it * 20f }, 10)

    @Test
    fun theLoopEndsWhereItBegan() {
        assertEquals(at(0f), at(1f))
        assertEquals(340f - 24f, at(0f).x, 0f)
    }

    @Test
    fun theFingerPullsInwardAndNeverLeavesTheRail() {
        (0..100).map { at(it / 100f) }.forEach { finger ->
            assertTrue(finger.x in 100f..316f)
            assertTrue(finger.y in 0f..200f)
        }
        assertTrue(at(0.5f).x < at(0.1f).x)
    }
}
