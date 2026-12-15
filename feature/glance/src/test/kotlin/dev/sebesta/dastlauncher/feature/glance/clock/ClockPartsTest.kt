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
}
