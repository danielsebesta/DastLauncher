package dev.sebesta.dastlauncher.feature.glance

import android.content.Context
import android.provider.Settings
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.util.Calendar

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "en-rUS")
internal class GlanceTimeTextTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val text = GlanceTimeText(context)

    @Test
    fun twentyFourHourClockKeepsLeadingMinuteZero() {
        setClockPreference("24")

        assertEquals("15:04", text.clockText(at(15, 4)))
    }

    @Test
    fun twelveHourClockUsesUnpaddedHourAndPeriodAtMidnight() {
        setClockPreference("12")

        assertEquals("12:04 AM", text.clockText(at(0, 4)))
        assertEquals("3:04 PM", text.clockText(at(15, 4)))
    }

    @Test
    fun dateFollowsAPerAppLanguageSwitchWithoutANewInstance() {
        val english = text.dateText(at(15, 4))

        RuntimeEnvironment.setQualifiers("de")
        val german = text.dateText(at(15, 4))

        assertEquals("Sat, Dec 12", english)
        assertTrue(german, german.contains("Dez"))
    }

    private fun setClockPreference(value: String) {
        Settings.System.putString(context.contentResolver, Settings.System.TIME_12_24, value)
    }

    private fun at(hour: Int, minute: Int): Long = Calendar.getInstance().apply {
        clear()
        set(2026, Calendar.DECEMBER, 12, hour, minute)
    }.timeInMillis
}
