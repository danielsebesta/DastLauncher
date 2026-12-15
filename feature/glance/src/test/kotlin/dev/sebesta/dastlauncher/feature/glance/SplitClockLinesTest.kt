package dev.sebesta.dastlauncher.feature.glance

import dev.sebesta.dastlauncher.feature.glance.clock.splitClockLines
import org.junit.Assert.assertEquals
import org.junit.Test

internal class SplitClockLinesTest {
    @Test
    fun colonSeparatesHoursAndMinutes() {
        assertEquals(listOf("15", "34"), splitClockLines("15:34"))
    }

    @Test
    fun dotSeparatorIsSplitToo() {
        assertEquals(listOf("15", "34"), splitClockLines("15.34"))
    }

    @Test
    fun trailingMarkerIsDropped() {
        assertEquals(listOf("8", "50"), splitClockLines("8:50 PM"))
    }

    @Test
    fun narrowNoBreakSpaceBeforeTheMarkerIsDropped() {
        assertEquals(listOf("8", "50"), splitClockLines("8:50\u202FPM"))
    }

    @Test
    fun leadingMarkerIsDropped() {
        assertEquals(listOf("8", "50"), splitClockLines("오후 8:50"))
    }

    @Test
    fun nonLatinDigitsAreKept() {
        assertEquals(listOf("٨", "٥٠"), splitClockLines("٨:٥٠ م"))
    }

    @Test
    fun clockWithoutSeparatorStaysWhole() {
        assertEquals(listOf("1534"), splitClockLines("1534"))
    }

    @Test
    fun clockWithoutDigitsStaysWhole() {
        assertEquals(listOf("noon"), splitClockLines("noon"))
    }
}
