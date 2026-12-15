package dev.sebesta.dastlauncher.feature.glance

import android.content.ComponentName
import android.content.Intent
import android.net.Uri
import android.provider.AlarmClock
import android.provider.CalendarContract
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** The intents a configured tap resolves to, in the order the launcher tries them. */
@RunWith(RobolectricTestRunner::class)
internal class GlanceIntentsTest {
    private val intents = GlanceIntents()
    private val now = 1_767_225_600_000L

    @Test
    fun `the clock default asks for alarms then timers`() {
        val candidates = intents.tap(GlanceTapAction.OpenClockApp, now)

        assertEquals(
            listOf(AlarmClock.ACTION_SHOW_ALARMS, AlarmClock.ACTION_SHOW_TIMERS),
            candidates.map { it.action },
        )
    }

    @Test
    fun `the calendar default opens today then the calendar app`() {
        val candidates = intents.tap(GlanceTapAction.OpenCalendar, now)

        assertEquals(Intent.ACTION_VIEW, candidates[0].action)
        assertEquals(
            CalendarContract.CONTENT_URI.buildUpon().appendPath("time").appendPath(now.toString()).build(),
            candidates[0].data,
        )
        assertEquals(Intent.ACTION_MAIN, candidates[1].action)
        assertTrue(candidates[1].categories!!.contains(Intent.CATEGORY_APP_CALENDAR))
    }

    @Test
    fun `a bound app tries its activity then its launcher`() {
        val candidates = intents.tap(
            GlanceTapAction.OpenApp("dev.example.app", "dev.example.app.Main"),
            now,
        )

        assertEquals(Intent.ACTION_MAIN, candidates[0].action)
        assertEquals(ComponentName("dev.example.app", "dev.example.app.Main"), candidates[0].component)
        assertEquals(Intent.ACTION_MAIN, candidates[1].action)
        assertEquals("dev.example.app", candidates[1].`package`)
        assertTrue(candidates[1].categories!!.contains(Intent.CATEGORY_LAUNCHER))
    }

    @Test
    fun `a bound app without an activity goes straight to its launcher`() {
        val candidates = intents.tap(GlanceTapAction.OpenApp("dev.example.app"), now)

        assertEquals(1, candidates.size)
        assertEquals("dev.example.app", candidates[0].`package`)
        assertTrue(candidates[0].categories!!.contains(Intent.CATEGORY_LAUNCHER))
    }

    @Test
    fun `home-owned and empty actions start nothing`() {
        listOf(
            GlanceTapAction.Nothing,
            GlanceTapAction.OpenSearch,
            GlanceTapAction.LockScreen,
        ).forEach { action ->
            assertTrue(intents.tap(action, now).isEmpty())
        }
    }

    @Test
    fun `the slot intents still resolve`() {
        val event = GlanceSlot.CalendarEvent(
            title = "Dentist",
            timeText = "16:30",
            beginMillis = 1L,
            endMillis = 2L,
            eventId = 7L,
        )

        val eventIntent = intents.event(event).first()
        assertEquals(Intent.ACTION_VIEW, eventIntent.action)
        assertEquals(Uri.withAppendedPath(CalendarContract.Events.CONTENT_URI, "7"), eventIntent.data)
        assertEquals(1L, eventIntent.getLongExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, -1L))

        assertEquals(Intent.ACTION_POWER_USAGE_SUMMARY, intents.battery().single().action)
        assertEquals(AlarmClock.ACTION_SHOW_ALARMS, intents.alarm().single().action)
        assertNull(intents.event(event).last().data)
    }
}
