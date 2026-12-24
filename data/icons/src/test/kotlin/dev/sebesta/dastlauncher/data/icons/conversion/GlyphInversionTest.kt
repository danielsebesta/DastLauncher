package dev.sebesta.dastlauncher.data.icons.conversion

import org.junit.Assert.assertEquals
import org.junit.Test

class GlyphInversionTest {
    @Test
    fun `a filled shape with a mark cut out turns into the mark`() {
        val plateWithHole = drawing { x, y -> x in 5..34 && y in 5..34 && !(x in 12..27 && y in 12..27) }

        val inverted = GlyphInversion.invert(plateWithHole, SIZE, SIZE)

        assertEquals("the mark is filled", 1f, inverted.at(20, 20), 0f)
        assertEquals("the plate is gone", 0f, inverted.at(8, 8), 0f)
        assertEquals("nothing outside", 0f, inverted.at(1, 1), 0f)
    }

    @Test
    fun `the soft edge of the shape leaves no outline behind`() {
        val soft = FloatArray(SIZE * SIZE) { index ->
            val x = index % SIZE
            val y = index / SIZE
            when (minOf(minOf(x - 5, 34 - x), minOf(y - 5, 34 - y))) {
                0 -> 0.6f
                in 1..6 -> 1f
                else -> 0f
            }
        }

        val inverted = GlyphInversion.invert(soft, SIZE, SIZE)

        assertEquals(0f, inverted.at(5, 20), 0f)
        assertEquals(1f, inverted.at(20, 20), 0f)
    }

    @Test
    fun `a solid mark is cut out of a round badge`() {
        val mark = drawing { x, y -> x in 14..25 && y in 14..25 }

        val inverted = GlyphInversion.invert(mark, SIZE, SIZE)

        assertEquals("the mark is empty", 0f, inverted.at(20, 20), 0f)
        assertEquals("the badge is filled", 1f, inverted.at(20, 6), 0f)
        assertEquals("the corner stays clear", 0f, inverted.at(0, 0), 0f)
    }

    @Test
    fun `the small eye of a letter does not count as the mark`() {
        val letter = drawing { x, y -> x in 10..29 && y in 10..29 && !(x in 18..21 && y in 18..21) }

        val inverted = GlyphInversion.invert(letter, SIZE, SIZE)

        assertEquals("the badge is filled", 1f, inverted.at(20, 5), 0f)
        assertEquals("the letter is empty", 0f, inverted.at(12, 12), 0f)
    }

    private fun drawing(covers: (Int, Int) -> Boolean) =
        FloatArray(SIZE * SIZE) { if (covers(it % SIZE, it / SIZE)) 1f else 0f }

    private fun FloatArray.at(x: Int, y: Int) = this[y * SIZE + x]

    private companion object {
        const val SIZE = 40
    }
}
