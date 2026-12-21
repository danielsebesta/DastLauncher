package dev.sebesta.dastlauncher.core.designsystem.shape

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class IconShapeInnerDiameterTest {
    @Test
    fun roundAndSquareShapesHoldTheWholeSafeZone() {
        listOf(AppIconShape.System, AppIconShape.Circle, AppIconShape.Square, AppIconShape.Squircle).forEach { shape ->
            assertEquals(shape.name, 1f, shape.innerDiameterFraction(), 0.02f)
        }
    }

    @Test
    fun spikyShapesHaveASmallerInnerCircle() {
        listOf(AppIconShape.SoftBurst, AppIconShape.Cookie4, AppIconShape.Clover4).forEach { shape ->
            val inner = shape.innerDiameterFraction()
            assertTrue("${shape.name} $inner", inner in 0.4f..0.95f)
        }
    }

    @Test
    fun everyShapeGivesAFiniteFraction() {
        AppIconShape.entries.forEach { shape ->
            val inner = shape.innerDiameterFraction()
            assertTrue("${shape.name} $inner", inner.isFinite() && inner in 0f..1f)
        }
    }
}
