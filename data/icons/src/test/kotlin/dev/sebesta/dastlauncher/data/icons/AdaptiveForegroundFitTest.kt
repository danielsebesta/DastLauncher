package dev.sebesta.dastlauncher.data.icons

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AdaptiveForegroundFitTest {
    @Test
    fun aLogoInsideTheShapeIsLeftAlone() {
        assertEquals(1f, AdaptiveForegroundFit.scale(disc(radius = 20), SIZE, innerDiameter = 1f), 0f)
    }

    @Test
    fun aLogoReachingPastASpikyShapeIsShrunkToItsInnerCircle() {
        val scale = AdaptiveForegroundFit.scale(disc(radius = 46), SIZE, innerDiameter = 0.8f)

        assertEquals(50f * 0.8f * 0.94f / 46.5f, scale, 0.02f)
    }

    @Test
    fun squareCornersPastACircleAreBroughtInside() {
        val square = FloatArray(SIZE * SIZE) { index ->
            val x = index % SIZE
            val y = index / SIZE
            if (x in 15 until 85 && y in 15 until 85) 1f else 0f
        }

        assertTrue(AdaptiveForegroundFit.scale(square, SIZE, innerDiameter = 1f) < 1f)
    }

    @Test
    fun aForegroundThatIsAWholePlateIsNotShrunk() {
        assertEquals(1f, AdaptiveForegroundFit.scale(FloatArray(SIZE * SIZE) { 1f }, SIZE, innerDiameter = 0.7f), 0f)
    }

    private fun disc(radius: Int): FloatArray = FloatArray(SIZE * SIZE) { index ->
        val x = index % SIZE - SIZE / 2 + 0.5f
        val y = index / SIZE - SIZE / 2 + 0.5f
        if (x * x + y * y <= radius * radius) 1f else 0f
    }

    private companion object {
        const val SIZE = 100
    }
}
