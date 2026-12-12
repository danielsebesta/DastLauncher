package dev.sebesta.dastlauncher.core.designsystem.motion

import androidx.compose.animation.core.SnapSpec
import androidx.compose.animation.core.SpringSpec
import org.junit.Assert.assertTrue
import org.junit.Test

class MotionSchemeTest {
    @Test
    fun `standard and expressive schemes animate with springs`() {
        listOf(false, true).forEach { expressive ->
            val scheme = motionSchemeFor(expressive = expressive, reducedMotion = false)

            assertTrue(scheme.defaultSpatialSpec<Float>() is SpringSpec)
            assertTrue(scheme.defaultEffectsSpec<Float>() is SpringSpec)
        }
    }

    @Test
    fun `expressive spatial motion bounces and standard does not`() {
        val expressive = motionSchemeFor(expressive = true, reducedMotion = false).defaultSpatialSpec<Float>()
        val standard = motionSchemeFor(expressive = false, reducedMotion = false).defaultSpatialSpec<Float>()

        assertTrue((expressive as SpringSpec).dampingRatio < (standard as SpringSpec).dampingRatio)
    }

    @Test
    fun `reduced motion snaps in both schemes`() {
        listOf(false, true).forEach { expressive ->
            val scheme = motionSchemeFor(expressive = expressive, reducedMotion = true)

            assertTrue(scheme.defaultSpatialSpec<Float>() is SnapSpec)
            assertTrue(scheme.fastSpatialSpec<Float>() is SnapSpec)
            assertTrue(scheme.slowEffectsSpec<Float>() is SnapSpec)
        }
    }
}
