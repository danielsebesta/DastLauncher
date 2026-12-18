package dev.sebesta.dastlauncher.data.icons

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class DerivedGlyphExtractorTest {

    @Test
    fun `white plate with blue logo loses the plate and keeps healthy coverage`() {
        val pixels = canvas(WHITE)
        disc(pixels, centre = 48, radius = 20, colour = BLUE)
        val alpha = DerivedGlyphExtractor.fromLegacy(pixels, SIZE, SIZE)
        val coverage = DerivedGlyphExtractor.coverageOf(alpha)
        assertTrue("coverage $coverage", coverage in 0.05f..0.45f)
        assertTrue(alpha[4 * SIZE + 4] < 0.1f)
        assertTrue(alpha[48 * SIZE + 48] > 0.8f)
    }

    @Test
    fun `gradient plate with light raster keeps inner structure`() {
        val pixels = IntArray(SIZE * SIZE) { index ->
            val x = index % SIZE
            argb(255, 30 + x, 60, 160 - x)
        }
        for (y in 24..72 step 12) {
            for (x in 20..76) pixels[y * SIZE + x] = WHITE
        }
        for (x in 24..72 step 12) {
            for (y in 20..76) pixels[y * SIZE + x] = WHITE
        }
        val alpha = DerivedGlyphExtractor.fromLegacy(pixels, SIZE, SIZE)
        val coverage = DerivedGlyphExtractor.coverageOf(alpha)
        assertTrue("coverage $coverage", coverage in 0.03f..0.55f)
        assertTrue(alpha[48 * SIZE + 48] > 0.5f)
        assertTrue(alpha[2 * SIZE + 2] < 0.2f)
    }

    @Test
    fun `diagonal opaque card does not become a solid block`() {
        val pixels = IntArray(SIZE * SIZE)
        for (y in 0 until SIZE) {
            for (x in 0 until SIZE) {
                if (x + y in 36..156 && abs(x - y) < 52) pixels[y * SIZE + x] = argb(255, 240, 238, 230)
            }
        }
        disc(pixels, centre = 48, radius = 12, colour = argb(255, 200, 40, 40))
        val alpha = DerivedGlyphExtractor.fromLegacy(pixels, SIZE, SIZE)
        val coverage = DerivedGlyphExtractor.coverageOf(alpha)
        assertTrue("coverage $coverage", coverage < 0.55f)
        assertTrue(alpha[48 * SIZE + 48] > 0.8f)
    }

    @Test
    fun `multicolour foreground keeps inner detail as graded alpha`() {
        val pixels = IntArray(SIZE * SIZE)
        disc(pixels, centre = 48, radius = 34, colour = argb(255, 40, 160, 90))
        disc(pixels, centre = 48, radius = 14, colour = argb(255, 250, 220, 60))
        val alpha = DerivedGlyphExtractor.fromForeground(pixels, SIZE, SIZE)
        assertNotNull(alpha)
        val fill = alpha!![24 * SIZE + 48]
        val detail = alpha[48 * SIZE + 48]
        assertTrue("fill $fill detail $detail", detail - fill > 0.25f)
        assertTrue(fill > 0.2f)
    }

    @Test
    fun `clean one colour foreground stays sharp and opaque foreground is refused`() {
        val pixels = IntArray(SIZE * SIZE)
        disc(pixels, centre = 48, radius = 30, colour = argb(255, 20, 20, 20))
        val alpha = DerivedGlyphExtractor.fromForeground(pixels, SIZE, SIZE)
        assertNotNull(alpha)
        assertEquals(1f, alpha!![48 * SIZE + 48], 0.001f)
        assertEquals(0f, alpha[2 * SIZE + 2], 0.001f)
        assertNull(DerivedGlyphExtractor.fromForeground(canvas(WHITE), SIZE, SIZE))
    }

    private fun canvas(colour: Int): IntArray = IntArray(SIZE * SIZE) { colour }

    private fun disc(pixels: IntArray, centre: Int, radius: Int, colour: Int) {
        for (y in 0 until SIZE) {
            for (x in 0 until SIZE) {
                val dx = x - centre
                val dy = y - centre
                if (dx * dx + dy * dy <= radius * radius) pixels[y * SIZE + x] = colour
            }
        }
    }

    private fun argb(a: Int, r: Int, g: Int, b: Int): Int =
        (a shl 24) or (r shl 16) or (g shl 8) or b

    private companion object {
        const val SIZE = 96
        val WHITE = (255 shl 24) or 0xFFFFFF
        val BLUE = (255 shl 24) or 0x1450C8
    }
}
