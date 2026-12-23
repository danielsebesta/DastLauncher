package dev.sebesta.dastlauncher.feature.apppopup.ui

import dev.sebesta.dastlauncher.feature.apppopup.RowChronometer
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class ChronometerTextTest {
    @Test
    fun aStopwatchCountsUpFromItsStart() {
        val stopwatch = RowChronometer(baseMillis = 10_000)

        assertEquals("00:00", chronometerText(stopwatch, nowMillis = 10_000))
        assertEquals("01:05", chronometerText(stopwatch, nowMillis = 75_900))
        assertEquals("1:00:00", chronometerText(stopwatch, nowMillis = 3_610_000))
    }

    @Test
    fun aTimerCountsDownAndPastItsEnd() {
        val timer = RowChronometer(baseMillis = 90_000, countsDown = true)

        assertEquals("01:30", chronometerText(timer, nowMillis = 0))
        assertEquals("00:01", chronometerText(timer, nowMillis = 89_000))
        assertEquals("\u221200:05", chronometerText(timer, nowMillis = 95_000))
    }
}
