package dev.sebesta.dastlauncher.feature.glance.clock

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

internal class SegmentGlyphsTest {
    private fun lit(char: Char) = Segment.entries.filter { SegmentGlyphs.isLit(char, it) }.toSet()

    private fun drawn(digit: Int): Set<Segment> = listOf(
        TOP[digit * 3 + 1] to Segment.Top,
        MIDDLE[digit * 3] to Segment.UpperLeft,
        MIDDLE[digit * 3 + 1] to Segment.Middle,
        MIDDLE[digit * 3 + 2] to Segment.UpperRight,
        BOTTOM[digit * 3] to Segment.LowerLeft,
        BOTTOM[digit * 3 + 1] to Segment.Bottom,
        BOTTOM[digit * 3 + 2] to Segment.LowerRight,
    ).filter { (mark, _) -> mark != ' ' }.map { (_, segment) -> segment }.toSet()

    @Test
    fun everyDigitLightsTheSegmentsOfASevenSegmentDisplay() {
        ('0'..'9').forEachIndexed { digit, char -> assertEquals("digit $char", drawn(digit), lit(char)) }
    }

    @Test
    fun arabicDigitsLightTheSameSegments() {
        assertEquals(lit('4'), lit('\u0664'))
        assertTrue(SegmentGlyphs.isDigit('\u0664'))
    }

    @Test
    fun aColonIsNarrowerThanADigit() {
        assertTrue(SegmentGlyphs.widthOf("1:30") < SegmentGlyphs.widthOf("1130"))
        assertEquals(0f, SegmentGlyphs.widthOf(""), 0f)
    }

    @Test
    fun aLeavingDigitIsMatchedFromTheMinutesSide() {
        assertEquals('9', SegmentGlyphs.leavingChar("10:00", "9:59", index = 1))
        assertNull(SegmentGlyphs.leavingChar("10:00", "9:59", index = 0))
        assertNull(SegmentGlyphs.leavingChar("10:00", null, index = 1))
    }

    private companion object {
        const val TOP = " _     _  _     _  _  _  _  _ "
        const val MIDDLE = "| |  | _| _||_||_ |_   ||_||_|"
        const val BOTTOM = "|_|  ||_  _|  | _||_|  ||_| _|"
    }
}
