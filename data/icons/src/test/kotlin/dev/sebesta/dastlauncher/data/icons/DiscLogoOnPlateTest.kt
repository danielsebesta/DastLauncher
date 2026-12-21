package dev.sebesta.dastlauncher.data.icons

import dev.sebesta.dastlauncher.data.icons.conversion.GlyphNormalizer
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

class DiscLogoOnPlateTest {
    @Test
    fun `a light disc logo on a dark plate layer keeps the whole disc and drops the plate`() {
        val alpha = DerivedGlyphExtractor.fromPlatedForeground(apertureOnRoundedPlate(), SIZE, SIZE)

        assertNotNull(alpha)
        val glyph = alpha!!
        val box = GlyphNormalizer.measure(glyph, SIZE, SIZE)
        val centre = SIZE / 2
        assertTrue("corner ${glyph[0]}", glyph[0] < 0.1f)
        assertTrue("hub ${glyph[centre * SIZE + centre]}", glyph[centre * SIZE + centre] < 0.5f)
        assertTrue("round ${box.boxWidth}x${box.boxHeight}", abs(box.boxWidth - box.boxHeight) <= 2)
        assertTrue("box fill ${box.boxCoverage}", box.boxCoverage < 0.8f)
        assertTrue("disc rim kept", litShareOnRing(glyph, centre, box.boxWidth / 2f - 3f) > 0.6f)
    }

    @Test
    fun `a layer without a plate is left to the other extractors`() {
        val pixels = IntArray(SIZE * SIZE)
        for (index in pixels.indices) {
            val x = index % SIZE - SIZE / 2
            val y = index / SIZE - SIZE / 2
            if (x * x + y * y < 20 * 20) pixels[index] = LIGHT
        }

        assertNull(DerivedGlyphExtractor.fromPlatedForeground(pixels, SIZE, SIZE))
    }

    private fun apertureOnRoundedPlate(): IntArray = IntArray(SIZE * SIZE) { index ->
        val px = index % SIZE
        val py = index / SIZE
        val x = px - SIZE / 2 + 0.5f
        val y = py - SIZE / 2 + 0.5f
        val radius = sqrt(x * x + y * y)
        val turn = (atan2(y, x) + Math.PI) / (2 * Math.PI) * BLADES + radius / SIZE * 2
        val blade = turn - turn.toInt()
        when {
            !insideRoundedSquare(px, py) -> 0
            radius < DISC_RADIUS && radius > HUB_RADIUS && blade > BLADE_GAP -> LIGHT
            else -> DARK
        }
    }

    private fun insideRoundedSquare(x: Int, y: Int): Boolean {
        val dx = maxOf(CORNER - x, x - (SIZE - 1 - CORNER), 0)
        val dy = maxOf(CORNER - y, y - (SIZE - 1 - CORNER), 0)
        return dx * dx + dy * dy <= CORNER * CORNER
    }

    private fun litShareOnRing(alpha: FloatArray, centre: Int, radius: Float): Float {
        val samples = 72
        val lit = (0 until samples).count { step ->
            val angle = step * 2 * Math.PI / samples
            val x = (centre + radius * cos(angle)).toInt().coerceIn(0, SIZE - 1)
            val y = (centre + radius * sin(angle)).toInt().coerceIn(0, SIZE - 1)
            alpha[y * SIZE + x] > 0.5f
        }
        return lit.toFloat() / samples
    }

    private companion object {
        const val SIZE = 96
        const val CORNER = 20
        const val BLADES = 7
        const val BLADE_GAP = 0.12f
        const val DISC_RADIUS = 33f
        const val HUB_RADIUS = 10f
        const val DARK = (255 shl 24) or 0x1D1D1D
        const val LIGHT = (255 shl 24) or 0xF1F1F1
    }
}
