package dev.sebesta.dastlauncher.data.icons.conversion

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class GlyphNormalizerTest {
    private val size = 96

    private fun canvas(): FloatArray = FloatArray(size * size)

    private fun block(alpha: FloatArray, left: Int, top: Int, width: Int, height: Int) {
        for (y in top until top + height) {
            for (x in left until left + width) alpha[y * size + x] = 1f
        }
    }

    private fun ring(alpha: FloatArray, centre: Int, radius: Int, thickness: Int) {
        for (y in 0 until size) {
            for (x in 0 until size) {
                val dx = x - centre
                val dy = y - centre
                val distance = kotlin.math.sqrt((dx * dx + dy * dy).toDouble())
                if (distance in (radius - thickness).toDouble()..radius.toDouble()) {
                    alpha[y * size + x] = 1f
                }
            }
        }
    }

    @Test
    fun `measure finds the tight box and coverage`() {
        val alpha = canvas()
        block(alpha, left = 20, top = 30, width = 40, height = 20)
        val measure = GlyphNormalizer.measure(alpha, size, size)
        assertEquals(20, measure.left)
        assertEquals(30, measure.top)
        assertEquals(40, measure.boxWidth)
        assertEquals(20, measure.boxHeight)
        assertEquals(1f, measure.boxCoverage, 0.001f)
        assertEquals(800f / (size * size), measure.coverage, 0.001f)
    }

    @Test
    fun `small glyph grows and large glyph shrinks to the same optical size`() {
        val small = canvas().also { block(it, left = 38, top = 38, width = 20, height = 20) }
        val large = canvas().also { block(it, left = 8, top = 8, width = 80, height = 80) }
        val smallBox = GlyphNormalizer.measure(
            GlyphNormalizer.normalize(small, size, size),
            size,
            size,
        ).boxWidth
        val largeBox = GlyphNormalizer.measure(
            GlyphNormalizer.normalize(large, size, size),
            size,
            size,
        ).boxWidth
        // Both land near 60% of the tile (dense blocks a little under), within a few pixels.
        assertTrue("small $smallBox", smallBox in 48..62)
        assertTrue("large $largeBox", largeBox in 48..62)
        assertTrue(abs(smallBox - largeBox) <= 4)
    }

    @Test
    fun `sparse glyph ends larger than a solid one of the same box`() {
        val solid = canvas().also { block(it, left = 28, top = 28, width = 40, height = 40) }
        val outline = canvas().also { ring(it, centre = 48, radius = 20, thickness = 3) }
        val solidBox = GlyphNormalizer.measure(
            GlyphNormalizer.normalize(solid, size, size),
            size,
            size,
        ).boxWidth
        val ringBox = GlyphNormalizer.measure(
            GlyphNormalizer.normalize(outline, size, size),
            size,
            size,
        ).boxWidth
        assertTrue("solid $solidBox ring $ringBox", ringBox > solidBox)
    }

    @Test
    fun `safe zone caps a hand enlarged glyph`() {
        val alpha = canvas().also { block(it, left = 28, top = 28, width = 40, height = 40) }
        val circle = GlyphNormalizer.measure(
            GlyphNormalizer.normalize(alpha, size, size, glyphScalePercent = 150, safeZoneFraction = 0.70f),
            size,
            size,
        ).boxWidth
        val square = GlyphNormalizer.measure(
            GlyphNormalizer.normalize(alpha, size, size, glyphScalePercent = 150, safeZoneFraction = 0.92f),
            size,
            size,
        ).boxWidth
        assertTrue("circle $circle", circle <= (size * 0.70f).toInt() + 1)
        assertTrue("square $square circle $circle", square > circle)
    }

    @Test
    fun `per icon size overrides the automatic size both ways`() {
        val alpha = canvas().also { block(it, left = 28, top = 28, width = 40, height = 40) }
        val auto = GlyphNormalizer.measure(GlyphNormalizer.normalize(alpha, size, size), size, size).boxWidth
        val smaller = GlyphNormalizer.measure(
            GlyphNormalizer.normalize(alpha, size, size, glyphScalePercent = 50),
            size,
            size,
        ).boxWidth
        val bigger = GlyphNormalizer.measure(
            GlyphNormalizer.normalize(alpha, size, size, glyphScalePercent = 140),
            size,
            size,
        ).boxWidth
        assertTrue(smaller < auto)
        assertTrue(bigger > auto)
    }

    @Test
    fun `wide glyph keeps its aspect and centres`() {
        val alpha = canvas().also { block(it, left = 8, top = 38, width = 80, height = 20) }
        val measure = GlyphNormalizer.measure(GlyphNormalizer.normalize(alpha, size, size), size, size)
        assertTrue(measure.boxWidth > measure.boxHeight * 3)
        assertTrue(abs(measure.left - (size - measure.right - 1)) <= 1)
        assertTrue(abs(measure.top - (size - measure.bottom - 1)) <= 1)
    }

    @Test
    fun `empty mask stays empty and dilation thickens strokes`() {
        assertTrue(GlyphNormalizer.measure(GlyphNormalizer.normalize(canvas(), size, size), size, size).isEmpty)
        val alpha = canvas().also { block(it, left = 46, top = 20, width = 4, height = 56) }
        val dilated = GlyphNormalizer.dilate(alpha, size, size, radius = 2)
        val before = GlyphNormalizer.measure(alpha, size, size).boxWidth
        val after = GlyphNormalizer.measure(dilated, size, size).boxWidth
        assertTrue("before $before after $after", after >= before + 2)
        assertEquals(alpha.toList(), GlyphNormalizer.dilate(alpha, size, size, radius = 0).toList())
    }
}
