package dev.sebesta.dastlauncher.data.icons.conversion

import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.core.designsystem.shape.GlyphSafeZone
import dev.sebesta.dastlauncher.core.designsystem.shape.glyphSafeZone
import dev.sebesta.dastlauncher.core.designsystem.shape.innerDiameterFraction
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs
import kotlin.math.hypot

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

    private fun enlarged(alpha: FloatArray, box: Float): FloatArray = GlyphNormalizer.normalize(
        alpha,
        size,
        size,
        glyphScalePercent = 150,
        safeZone = GlyphSafeZone(box = box, circle = 1.4f),
    )

    private fun cross(alpha: FloatArray, thickness: Int) {
        for (y in 0 until size) {
            for (x in 0 until size) {
                if (abs(x - y) <= thickness || abs(x + y - size + 1) <= thickness) alpha[y * size + x] = 1f
            }
        }
    }

    private fun inkBox(alpha: FloatArray): IntArray {
        val inked = alpha.indices.filter { alpha[it] > 0.25f }
        return intArrayOf(
            inked.minOf { it % size },
            inked.minOf { it / size },
            inked.maxOf { it % size } + 1,
            inked.maxOf { it / size } + 1,
        )
    }

    private fun longestShare(alpha: FloatArray): Float {
        val (left, top, right, bottom) = inkBox(alpha).toList()
        return maxOf(right - left, bottom - top) / size.toFloat()
    }

    @Test
    fun `a glyph left in a corner by a removed plate ends in the middle`() {
        val alpha = canvas()
        block(alpha, left = 10, top = 12, width = 40, height = 16)
        for (y in 28 until 86) for (x in 10 until 86) alpha[y * size + x] = 0.12f
        alpha[90 * size + 90] = 1f

        val (left, top, right, bottom) = inkBox(GlyphNormalizer.normalize(alpha, size, size)).toList()

        assertEquals(size / 2f, (left + right) / 2f, 1f)
        assertEquals(size / 2f, (top + bottom) / 2f, 1f)
    }

    @Test
    fun `an edge to edge glyph stays inside the notches of every shape`() {
        val alpha = canvas().also { cross(it, thickness = 5) }
        AppIconShape.entries.forEach { shape ->
            val result = GlyphNormalizer.normalize(alpha, size, size, safeZone = shape.glyphSafeZone())
            val radius = size * shape.innerDiameterFraction() / 2f
            val outside = result.indices.count { index ->
                val reach = hypot(index % size + 0.5f - size / 2f, index / size + 0.5f - size / 2f)
                result[index] > 0.05f && reach > radius
            }
            val square = shape in setOf(AppIconShape.Square, AppIconShape.RoundedSquare, AppIconShape.Squircle)
            if (!square) assertEquals(shape.name, 0, outside)
            assertTrue(shape.name, longestShare(result) in 0.40f..0.60f)
        }
    }

    @Test
    fun `dense and thin glyphs keep to their shares of the icon`() {
        val dense = canvas().also { block(it, left = 0, top = 0, width = size, height = size) }
        val thin = canvas().also { ring(it, centre = 48, radius = 46, thickness = 5) }

        assertEquals(0.53f, longestShare(GlyphNormalizer.normalize(dense, size, size)), 0.02f)
        assertEquals(0.58f, longestShare(GlyphNormalizer.normalize(thin, size, size)), 0.02f)
    }

    @Test
    fun `a well made glyph keeps its size and never shrinks to a dot`() {
        val native = canvas().also { ring(it, centre = 48, radius = 27, thickness = 7) }

        assertEquals(longestShare(native), longestShare(GlyphNormalizer.normalize(native, size, size)), 0.04f)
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
        assertTrue("small $smallBox", smallBox in 49..53)
        assertTrue("large $largeBox", largeBox in 49..53)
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
        val alpha = canvas().also { ring(it, centre = 48, radius = 20, thickness = 3) }
        val circle = GlyphNormalizer.measure(
            GlyphNormalizer.normalize(
                alpha,
                size,
                size,
                glyphScalePercent = 150,
                safeZone = GlyphSafeZone(box = 0.70f, circle = 1.4f),
            ),
            size,
            size,
        ).boxWidth
        val square = GlyphNormalizer.measure(
            GlyphNormalizer.normalize(
                alpha,
                size,
                size,
                glyphScalePercent = 150,
                safeZone = GlyphSafeZone(box = 0.92f, circle = 1.4f),
            ),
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
        val dilated = GlyphNormalizer.dilate(alpha, size, size, radius = 2f)
        val before = GlyphNormalizer.measure(alpha, size, size).boxWidth
        val after = GlyphNormalizer.measure(dilated, size, size).boxWidth
        assertTrue("before $before after $after", after >= before + 2)
        assertEquals(alpha.toList(), GlyphNormalizer.dilate(alpha, size, size, radius = 0f).toList())
    }

    @Test
    fun `every step of thickness adds ink to a stroke`() {
        val alpha = canvas().also { block(it, left = 46, top = 20, width = 4, height = 56) }

        val ink = (0..IconConversion.MAX_OUTLINE_PERCENT step 5).map { percent ->
            GlyphNormalizer.outlined(alpha, size, size, percent).sum()
        }

        ink.zipWithNext().forEach { (thinner, thicker) -> assertTrue("$thicker after $thinner", thicker > thinner) }
    }
}
