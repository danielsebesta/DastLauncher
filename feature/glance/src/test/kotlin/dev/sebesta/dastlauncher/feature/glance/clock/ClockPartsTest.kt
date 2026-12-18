package dev.sebesta.dastlauncher.feature.glance.clock

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

internal class ClockPartsTest {
    @Test
    fun aTwentyFourHourClockSplitsIntoHoursAndMinutes() {
        val parts = ClockParts.of("15:34")
        assertEquals("15", parts.hours)
        assertEquals("34", parts.minutes)
        assertEquals(15, parts.hourValue)
        assertEquals(34, parts.minuteValue)
    }

    @Test
    fun aTwelveHourClockLosesItsMarker() {
        val parts = ClockParts.of("8:50 PM")
        assertEquals("8", parts.hours)
        assertEquals("50", parts.minutes)
        assertEquals("8:50 PM", parts.whole)
    }

    @Test
    fun digitsListHoursFirst() {
        assertEquals(listOf("1", "5", "3", "4"), ClockParts.of("15:34").digits)
        assertEquals(listOf("8", "5", "0"), ClockParts.of("8:50 PM").digits)
        assertEquals(listOf("1", "5"), ClockParts.of("15:34").hourDigits)
        assertEquals(listOf("3", "4"), ClockParts.of("15:34").minuteDigits)
    }

    @Test
    fun aClockWithoutTwoNumbersHasNoMinutes() {
        val parts = ClockParts.of("noon")
        assertNull(parts.minutes)
        assertNull(parts.minuteValue)
        assertEquals("noon", parts.whole)
    }

    @Test
    fun anEmptyClockHasNothingToDraw() {
        val parts = ClockParts.of("")
        assertNull(parts.minutes)
        assertEquals("", parts.whole)
        assertNull(parts.hourValue)
    }

    @Test
    fun digitsOfOtherScriptsAreNumbers() {
        val parts = ClockParts.of("١٥:٣٤")
        assertEquals(15, parts.hourValue)
        assertEquals(34, parts.minuteValue)
    }

    @Test
    fun aNumberNoClockCanHaveIsNotANumber() {
        assertNull(ClockParts.of("15:99").minuteValue)
    }

    @Test
    fun `a marker before the time is not part of either line`() {
        assertEquals(listOf("8", "50"), splitClockLines("오후 8:50"))
    }

    @Test
    fun `a dot separator splits like a colon`() {
        assertEquals(listOf("15", "34"), splitClockLines("15.34"))
    }

    @Test
    fun `only the first two digit runs are the time`() {
        assertEquals(listOf("7", "08"), splitClockLines("7:08:09"))
    }

    @Test
    fun `surrounding whitespace is trimmed from the whole text`() {
        val parts = ClockParts.of("  9:05  ")

        assertEquals("9:05", parts.whole)
        assertEquals("9", parts.hours)
        assertEquals("05", parts.minutes)
        assertEquals(5, parts.minuteValue)
    }

    @Test
    fun `a single digit run has no minutes`() {
        val parts = ClockParts.of("7 PM")

        assertEquals("7 PM", parts.hours)
        assertNull(parts.minutes)
        assertNull(parts.hourValue)
    }

    @Test
    fun `midnight and the 24 hour read as numbers`() {
        assertEquals(0, ClockParts.of("0:00").hourValue)
        assertEquals(24, ClockParts.of("24:00").hourValue)
    }

    @Test
    fun `a long digit run does not overflow into a small number`() {
        assertNull(ClockParts.of("12345678901234567890:00").hourValue)
    }
}
