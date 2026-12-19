package dev.sebesta.dastlauncher.core.designsystem.shape

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class IconSafeZoneTest {
    @Test
    fun `every shape has a safe zone inside the tile`() {
        for (shape in AppIconShape.entries) {
            val fraction = shape.glyphSafeZoneFraction()
            assertTrue("$shape $fraction", fraction in 0.5f..1f)
        }
    }

    @Test
    fun `circle and system hold the inscribed square`() {
        assertEquals(0.70f, AppIconShape.Circle.glyphSafeZoneFraction(), 0.001f)
        assertEquals(
            AppIconShape.Circle.glyphSafeZoneFraction(),
            AppIconShape.System.glyphSafeZoneFraction(),
            0.001f,
        )
    }

    @Test
    fun `squarer shapes hold more glyph than rounder ones`() {
        assertTrue(
            AppIconShape.Square.glyphSafeZoneFraction() >
                AppIconShape.RoundedSquare.glyphSafeZoneFraction(),
        )
        assertTrue(
            AppIconShape.RoundedSquare.glyphSafeZoneFraction() >
                AppIconShape.Squircle.glyphSafeZoneFraction(),
        )
        assertTrue(
            AppIconShape.Squircle.glyphSafeZoneFraction() >
                AppIconShape.Circle.glyphSafeZoneFraction(),
        )
        // The expressive outlines pinch, so none of them beats the circle by much.
        for (shape in AppIconShape.entries.filter { it.isExpressive }) {
            assertTrue(
                "$shape",
                shape.glyphSafeZoneFraction() <= AppIconShape.Circle.glyphSafeZoneFraction() + 0.01f,
            )
        }
    }
}
