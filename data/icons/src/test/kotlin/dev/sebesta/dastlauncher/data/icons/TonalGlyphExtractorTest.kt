package dev.sebesta.dastlauncher.data.icons

import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TonalGlyphExtractorTest {
    private val size = 96
    private val white = argb(0xFF, 0xFF, 0xFF)

    private fun argb(r: Int, g: Int, b: Int, a: Int = 0xFF): Int = (a shl 24) or (r shl 16) or (g shl 8) or b

    private fun index(x: Int, y: Int) = y * size + x

    private fun whiteSquareWithLogo(): IntArray = IntArray(size * size) { white }.also { pixels ->
        for (y in 30 until 66) for (x in 30 until 66) pixels[index(x, y)] = argb(0x1E, 0x40, 0x9A)
    }

    private fun whiteSquareWithGradientLogo(): IntArray = IntArray(size * size) { white }.also { pixels ->
        for (y in 24 until 72) {
            for (x in 24 until 72) {
                val shade = 40 + (x - 24) * 3
                pixels[index(x, y)] = argb(shade, shade / 2, 0x20)
            }
        }
    }

    @Test
    fun `an opaque white square keeps its logo and loses its plate`() {
        val alpha = checkNotNull(TonalGlyphExtractor.alpha(whiteSquareWithLogo(), size, size))

        assertTrue("logo ${alpha[index(48, 48)]}", alpha[index(48, 48)] > 0.9f)
        assertTrue("corner ${alpha[index(4, 4)]}", alpha[index(4, 4)] < 0.05f)
    }

    @Test
    fun `a logo drawn in gradients keeps its shading instead of becoming one flat silhouette`() {
        val alpha = checkNotNull(TonalGlyphExtractor.alpha(whiteSquareWithGradientLogo(), size, size))

        val tones = (24 until 72 step 8).map { x -> alpha[index(x, 48)] }
        assertTrue("tones $tones", tones.toSet().size >= 4)
        assertTrue("tones $tones", tones.zipWithNext().all { (left, right) -> right <= left + 0.01f })
    }

    @Test
    fun `a flat single colour plate has nothing to keep`() {
        assertNull(TonalGlyphExtractor.alpha(IntArray(size * size) { argb(0x30, 0x80, 0x40) }, size, size))
    }

    @Test
    fun `a fully transparent image has nothing to keep`() {
        assertNull(TonalGlyphExtractor.alpha(IntArray(size * size), size, size))
    }

    @Test
    fun `a filled square glyph is a blob, not a usable glyph`() {
        val square = FloatArray(size * size) { i -> if (i % size in 20 until 76 && i / size in 20 until 76) 1f else 0f }
        val ring = FloatArray(size * size) { i ->
            val dx = i % size - 48
            val dy = i / size - 48
            val radius = dx * dx + dy * dy
            if (radius in 400..784) 1f else 0f
        }

        assertTrue(!DerivedGlyphExtractor.isUsable(square, size, size))
        assertTrue(DerivedGlyphExtractor.isUsable(ring, size, size))
    }
}
