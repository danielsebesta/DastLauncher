package dev.sebesta.dastlauncher.feature.glance.clock

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

internal class SegmentGlyphsTest {
    private fun lit(char: Char) = Segment.entries.filter { SegmentGlyphs.isLit(char, it) }.toSet()

    @Test
    fun everyDigitLightsItsOwnSetOfSegments() {
        assertEquals(10, ('0'..'9').map(::lit).toSet().size)
        assertEquals(setOf(Segment.UpperRight, Segment.LowerRight), lit('1'))
        assertEquals(Segment.entries.toSet(), lit('8'))
        assertFalse(SegmentGlyphs.isLit('0', Segment.Middle))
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
}
