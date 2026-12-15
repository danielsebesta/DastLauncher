package dev.sebesta.dastlauncher.feature.glance

import android.content.Context
import android.provider.Settings
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.feature.glance.clock.splitClockLines
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Calendar

/** The two-line clock's lines for the text each locale's own formatter writes, so no marker reaches them. */
@RunWith(RobolectricTestRunner::class)
internal class TwoLineClockLocaleTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val text = GlanceTimeText(context)

    @Test
    @Config(qualifiers = "en-rUS")
    fun englishTwelveHourHasNoMarker() {
        setClockPreference("12")

        assertEquals(listOf("8", "50"), linesAt(20, 50))
    }

    @Test
    @Config(qualifiers = "en-rUS")
    fun englishTwentyFourHourKeepsTheHour() {
        setClockPreference("24")

        assertEquals(listOf("14", "30"), linesAt(14, 30))
    }

    @Test
    @Config(qualifiers = "cs-rCZ")
    fun czechTwentyFourHourKeepsTheHour() {
        setClockPreference("24")

        assertEquals(listOf("14", "30"), linesAt(14, 30))
    }

    @Test
    @Config(qualifiers = "fi-rFI")
    fun finnishDotSeparatorSplits() {
        setClockPreference("24")

        assertEquals(listOf("15", "34"), linesAt(15, 34))
    }

    @Test
    @Config(qualifiers = "ko-rKR")
    fun koreanLeadingMarkerIsDropped() {
        setClockPreference("12")

        assertEquals(listOf("8", "50"), linesAt(20, 50))
    }

    @Test
    @Config(qualifiers = "en-rUS")
    fun accessibilityTextKeepsTheMarker() {
        setClockPreference("12")

        assertEquals("8:50 PM", text.clockText(at(20, 50)).replace('\u202F', ' '))
    }

    private fun linesAt(hour: Int, minute: Int): List<String> = splitClockLines(text.clockText(at(hour, minute)))

    private fun setClockPreference(value: String) {
        Settings.System.putString(context.contentResolver, Settings.System.TIME_12_24, value)
    }

    private fun at(hour: Int, minute: Int): Long = Calendar.getInstance().apply {
        clear()
        set(2026, Calendar.DECEMBER, 12, hour, minute)
    }.timeInMillis
}
