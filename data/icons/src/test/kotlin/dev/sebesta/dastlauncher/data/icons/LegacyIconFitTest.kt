package dev.sebesta.dastlauncher.data.icons

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LegacyIconFitTest {
    @Test
    fun aSmallIconWithAWideMarginIsScaledUpAroundItsOwnCentre() {
        val alpha = square(left = 30, top = 20, side = 40)

        val fit = LegacyIconFit.of(alpha, SIZE, SIZE)

        assertTrue("scale ${fit.scale}", fit.scale > 2f)
        assertEquals(50f, fit.centreX, 0.001f)
        assertEquals(40f, fit.centreY, 0.001f)
    }

    @Test
    fun anEdgeToEdgeSquareShrinksALittleToWeighLikeARoundIcon() {
        val fit = LegacyIconFit.of(square(left = 0, top = 0, side = SIZE), SIZE, SIZE)

        assertTrue("scale ${fit.scale}", fit.scale in 0.85f..0.95f)
    }

    @Test
    fun twoIconsWithDifferentMarginsEndTheSameSize() {
        val small = LegacyIconFit.of(square(left = 25, top = 25, side = 50), SIZE, SIZE)
        val large = LegacyIconFit.of(square(left = 10, top = 10, side = 80), SIZE, SIZE)

        assertEquals(50f * small.scale, 80f * large.scale, 0.5f)
    }

    @Test
    fun anEmptyBitmapIsLeftAlone() {
        assertEquals(LegacyIconFit.Unchanged, LegacyIconFit.of(FloatArray(SIZE * SIZE), SIZE, SIZE))
    }

    private fun square(left: Int, top: Int, side: Int): FloatArray = FloatArray(SIZE * SIZE) { index ->
        val x = index % SIZE
        val y = index / SIZE
        if (x in left until left + side && y in top until top + side) 1f else 0f
    }

    private companion object {
        const val SIZE = 100
    }
}
