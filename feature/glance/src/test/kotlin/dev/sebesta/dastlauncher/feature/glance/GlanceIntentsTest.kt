package dev.sebesta.dastlauncher.feature.glance

import android.content.ComponentName
import android.content.Intent
import android.net.Uri
import android.provider.AlarmClock
import android.provider.CalendarContract
import android.provider.Settings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
internal class GlanceIntentsTest {
    private val intents = GlanceIntents()
    private val now = 1_767_225_600_000L
    private val event = GlanceSlot.CalendarEvent(
        title = "Dentist",
        timeText = "16:30",
        beginMillis = 1L,
        endMillis = 2L,
        eventId = 7L,
    )

    private fun Intent.isCalendarApp() =
        action == Intent.ACTION_MAIN && selector?.categories.orEmpty().contains(Intent.CATEGORY_APP_CALENDAR)

    private fun calendarAt(millis: Long): Uri =
        CalendarContract.CONTENT_URI.buildUpon().appendPath("time").appendPath(millis.toString()).build()

    @Test
    fun `the clock default asks for alarms then timers`() {
        val candidates = intents.tap(GlanceTapAction.OpenClockApp, GlanceTapAction.ClockDefault, now)

        assertEquals(
            listOf(AlarmClock.ACTION_SHOW_ALARMS, AlarmClock.ACTION_SHOW_TIMERS),
            candidates.map { it.action },
        )
    }

    @Test
    fun `the calendar default opens today then any calendar app`() {
        val candidates = intents.tap(GlanceTapAction.OpenCalendar, GlanceTapAction.DateDefault, now)

        assertEquals(2, candidates.size)
        assertEquals(Intent.ACTION_VIEW, candidates[0].action)
        assertEquals(calendarAt(now), candidates[0].data)
        assertTrue(candidates[1].isCalendarApp())
    }

    @Test
    fun `a bound app tries its activity, its launcher, then the default`() {
        val candidates = intents.tap(
            GlanceTapAction.OpenApp("dev.example.app", "dev.example.app.Main"),
            GlanceTapAction.ClockDefault,
            now,
        )

        assertEquals(ComponentName("dev.example.app", "dev.example.app.Main"), candidates[0].component)
        assertEquals("dev.example.app", candidates[1].`package`)
        assertTrue(candidates[1].categories!!.contains(Intent.CATEGORY_LAUNCHER))
        assertEquals(
            listOf(AlarmClock.ACTION_SHOW_ALARMS, AlarmClock.ACTION_SHOW_TIMERS),
            candidates.drop(2).map { it.action },
        )
    }

    @Test
    fun `a bound app without an activity goes to its launcher, then the date default`() {
        val candidates = intents.tap(GlanceTapAction.OpenApp("dev.example.app"), GlanceTapAction.DateDefault, now)

        assertEquals("dev.example.app", candidates[0].`package`)
        assertEquals(calendarAt(now), candidates[1].data)
        assertTrue(candidates[2].isCalendarApp())
        assertEquals(3, candidates.size)
    }

    @Test
    fun `an app fallback never chains into another app`() {
        val candidates = intents.tap(
            GlanceTapAction.OpenApp("dev.example.app"),
            GlanceTapAction.OpenApp("dev.other.app"),
            now,
        )

        assertEquals(listOf("dev.example.app"), candidates.map { it.`package` })
    }

    @Test
    fun `home-owned and empty actions start nothing`() {
        listOf(
            GlanceTapAction.Nothing,
            GlanceTapAction.OpenSearch,
            GlanceTapAction.LockScreen,
        ).forEach { action ->
            assertTrue(intents.tap(action, GlanceTapAction.ClockDefault, now).isEmpty())
        }
    }

    @Test
    fun `an event opens itself, then its day, then any calendar app`() {
        val candidates = intents.event(event)

        assertEquals(Intent.ACTION_VIEW, candidates[0].action)
        assertEquals(Uri.withAppendedPath(CalendarContract.Events.CONTENT_URI, "7"), candidates[0].data)
        assertEquals(1L, candidates[0].getLongExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, -1L))
        assertEquals(2L, candidates[0].getLongExtra(CalendarContract.EXTRA_EVENT_END_TIME, -1L))
        assertEquals(calendarAt(1L), candidates[1].data)
        assertTrue(candidates[2].isCalendarApp())
    }

    @Test
    fun `the alarm falls back to the alarm list`() {
        assertEquals(listOf(AlarmClock.ACTION_SHOW_ALARMS), intents.alarm().map { it.action })
    }

    @Test
    fun `the battery tries usage, then the saver, then settings`() {
        assertEquals(
            listOf(
                Intent.ACTION_POWER_USAGE_SUMMARY,
                Settings.ACTION_BATTERY_SAVER_SETTINGS,
                Settings.ACTION_SETTINGS,
            ),
            intents.battery().map { it.action },
        )
    }

    @Test
    fun `bluetooth opens its settings, then settings`() {
        assertEquals(
            listOf(Settings.ACTION_BLUETOOTH_SETTINGS, Settings.ACTION_SETTINGS),
            intents.bluetooth().map { it.action },
        )
    }

    @Test
    fun `steps open Health Connect, then settings`() {
        assertEquals(
            listOf("android.health.connect.action.HEALTH_HOME_SETTINGS", Settings.ACTION_SETTINGS),
            intents.healthConnect().map { it.action },
        )
    }

    @Test
    fun `steps access opens the page of this app in Health Connect first`() {
        val candidates = intents.healthConnectAccess("dev.example")

        assertEquals("android.health.connect.action.MANAGE_HEALTH_PERMISSIONS", candidates.first().action)
        assertEquals("dev.example", candidates.first().getStringExtra(Intent.EXTRA_PACKAGE_NAME))
        assertEquals(Settings.ACTION_SETTINGS, candidates.last().action)
    }

    @Test
    fun `do not disturb opens its settings, then sound, then settings`() {
        assertEquals(
            listOf("android.settings.ZEN_MODE_SETTINGS", Settings.ACTION_SOUND_SETTINGS, Settings.ACTION_SETTINGS),
            intents.doNotDisturb().map { it.action },
        )
    }
}
