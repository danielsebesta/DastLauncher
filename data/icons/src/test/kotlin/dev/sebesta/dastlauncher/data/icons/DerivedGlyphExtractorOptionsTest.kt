package dev.sebesta.dastlauncher.data.icons

import dev.sebesta.dastlauncher.data.icons.conversion.GlyphNormalizer
import dev.sebesta.dastlauncher.data.icons.conversion.GlyphPolarity
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DerivedGlyphExtractorOptionsTest {
    private val size = 96

    private fun argb(a: Int, r: Int, g: Int, b: Int): Int = (a shl 24) or (r shl 16) or (g shl 8) or b

    private val white = argb(255, 255, 255, 255)
    private val blue = argb(255, 30, 80, 200)

    private fun plateWithDisc(): IntArray {
        val pixels = IntArray(size * size) { white }
        for (y in 0 until size) {
            for (x in 0 until size) {
                val dx = x - 48
                val dy = y - 48
                if (dx * dx + dy * dy <= 20 * 20) pixels[y * size + x] = blue
            }
        }
        return pixels
    }

    @Test
    fun `default options reproduce the old extraction`() {
        val pixels = plateWithDisc()
        val old = DerivedGlyphExtractor.fromLegacy(pixels, size, size)
        val new = DerivedGlyphExtractor.fromLegacy(pixels, size, size, GlyphExtractionOptions())
        assertTrue(old.contentEquals(new))
        assertTrue(DerivedGlyphExtractor.isUsable(new))
    }

    @Test
    fun `inverted polarity makes the plate the glyph with the drawing cut out`() {
        val alpha = DerivedGlyphExtractor.fromLegacy(
            plateWithDisc(),
            size,
            size,
            GlyphExtractionOptions(polarity = GlyphPolarity.Inverted),
        )
        // The disc centre is the cut-out, the plate around it is the glyph.
        assertTrue("centre ${alpha[48 * size + 48]}", alpha[48 * size + 48] < 0.3f)
        assertTrue(DerivedGlyphExtractor.coverageOf(alpha) > 0.2f)
    }

    @Test
    fun `normal polarity never inverts or edge maps a solid plate`() {
        val pixels = IntArray(size * size) { blue }
        val alpha = DerivedGlyphExtractor.fromLegacy(
            pixels,
            size,
            size,
            GlyphExtractionOptions(polarity = GlyphPolarity.Normal),
        )
        // The whole plate is one colour: nothing separates, and the person said not to invert, so the
        // result is honestly unusable and the caller falls back instead of inventing a glyph.
        assertFalse(DerivedGlyphExtractor.isUsable(alpha))
    }

    @Test
    fun `outline thickens and size scales the extracted glyph`() {
        val pixels = plateWithDisc()
        val plain = DerivedGlyphExtractor.fromLegacy(pixels, size, size, GlyphExtractionOptions())
        val outlined = DerivedGlyphExtractor.fromLegacy(
            pixels,
            size,
            size,
            GlyphExtractionOptions(outlinePercent = 100),
        )
        assertTrue(
            DerivedGlyphExtractor.coverageOf(outlined) > DerivedGlyphExtractor.coverageOf(plain),
        )
        val bigger = DerivedGlyphExtractor.fromLegacy(
            pixels,
            size,
            size,
            GlyphExtractionOptions(glyphScalePercent = 140),
        )
        val plainBox = GlyphNormalizer.measure(plain, size, size).boxWidth
        val biggerBox = GlyphNormalizer.measure(bigger, size, size).boxWidth
        assertTrue("plain $plainBox bigger $biggerBox", biggerBox > plainBox)
    }

    @Test
    fun `safe zone caps the extracted glyph inside a circle`() {
        val alpha = DerivedGlyphExtractor.fromLegacy(
            plateWithDisc(),
            size,
            size,
            GlyphExtractionOptions(glyphScalePercent = 150, safeZoneFraction = 0.70f),
        )
        val box = GlyphNormalizer.measure(alpha, size, size).boxWidth
        assertTrue("box $box", box <= (size * 0.70f).toInt() + 1)
    }

    @Test
    fun `foreground glyph is normalised to the same optical size as a legacy one`() {
        // A small separated logo in a transparent foreground used to stay small.
        val foreground = IntArray(size * size)
        for (y in 38 until 58) {
            for (x in 38 until 58) foreground[y * size + x] = blue
        }
        val alpha = DerivedGlyphExtractor.fromForeground(foreground, size, size)
        assertTrue(alpha != null)
        val box = GlyphNormalizer.measure(alpha!!, size, size).boxWidth
        assertTrue("box $box", box in 48..64)
    }

    @Test
    fun `empty and solid masks are not usable glyphs`() {
        assertFalse(DerivedGlyphExtractor.isUsable(FloatArray(size * size)))
        assertFalse(DerivedGlyphExtractor.isUsable(FloatArray(size * size) { 1f }))
        val half = FloatArray(size * size) { if (it % 2 == 0) 1f else 0f }
        assertTrue(DerivedGlyphExtractor.isUsable(half))
    }
}
