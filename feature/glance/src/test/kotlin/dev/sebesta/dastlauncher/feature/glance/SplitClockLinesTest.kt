package dev.sebesta.dastlauncher.feature.glance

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
    fun twelveHourMarkerStaysOnTheSecondLine() {
        assertEquals(listOf("3", "34 PM"), splitClockLines("3:34 PM"))
    }

    @Test
    fun clockWithoutSeparatorStaysWhole() {
        assertEquals(listOf("1534"), splitClockLines("1534"))
    }

    @Test
    fun leadingMarkerKeepsTheClockWhole() {
        assertEquals(listOf("PM 3:34"), splitClockLines("PM 3:34"))
    }
}
