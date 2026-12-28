package dev.sebesta.dastlauncher.feature.glance

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.LocalDate
import java.time.ZoneOffset
import java.util.Calendar
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "en-rGB")
internal class NextCalendarSlotRuleTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val clock = FakeGlanceClock(GlanceTimeText(context))
    private val timeText = GlanceTimeText(context)
    private val source = FakeNextCalendarSource()
    private val access = FakeCalendarAccess(grantedState = true)
    private val alarm = FakeNextAlarmSource()
    private val battery = FakeBatterySource()
    private val preferences = FakeMutableGlancePreferences(nextEvent = true)

    private val now = moment(12, 14, 5)

    @Before
    fun grantCalendar() {
        access.grantedState = true
        access.dismissed = false
        source.events = emptyList()
        source.queries.clear()
        alarm.trigger = null
        battery.snapshot = null
    }

    private fun imminent() = NextCalendarSlotRule(
        source,
        access,
        CalendarEventText(context, timeText),
        NextCalendarSlotRule.Window.Imminent,
        preferences,
    )

    private fun later() = NextCalendarSlotRule(
        source,
        access,
        CalendarEventText(context, timeText),
        NextCalendarSlotRule.Window.Later,
        preferences,
    )

    private fun allDay() = NextCalendarSlotRule(
        source,
        access,
        CalendarEventText(context, timeText),
        NextCalendarSlotRule.Window.AllDay,
        preferences,
    )

    private fun holiday(firstDay: Int, dayAfterLast: Int) = event(
        title = "Holiday",
        begin = utcMidnight(firstDay),
        end = utcMidnight(dayAfterLast),
        allDay = true,
    )

    private fun utcMidnight(day: Int): Long {
        val local = moment(day, 12)
        val calendar = Calendar.getInstance().apply { timeInMillis = local }
        return LocalDate.of(
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH) + 1,
            calendar.get(Calendar.DAY_OF_MONTH),
        ).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
    }

    private fun prompt() = CalendarPromptSlotRule(access, preferences)

    private fun slots(): GlanceSlots = DeviceGlanceSlots(
        listOf(
            imminent(),
            NextAlarmSlotRule(clock, alarm),
            BatterySlotRule(battery, preferences),
            later(),
            allDay(),
            prompt(),
        ),
    )

    private fun event(
        title: String = "Dentist",
        begin: Long,
        end: Long = begin + 1.hours.inWholeMilliseconds,
        eventId: Long = 7L,
        allDay: Boolean = false,
        cancelled: Boolean = false,
        declined: Boolean = false,
    ) = CalendarEventSnapshot(
        eventId = eventId,
        title = title,
        beginMillis = begin,
        endMillis = end,
        allDay = allDay,
        cancelled = cancelled,
        declined = declined,
    )

    @Test
    fun anEventStartingWithinThirtyMinutesShowsInMinutes() {
        source.events = listOf(event(begin = now + 25.minutes.inWholeMilliseconds))

        val slot = imminent().slotAt(now) as GlanceSlot.CalendarEvent

        assertEquals("Dentist", slot.title)
        assertEquals("in 25 minutes", slot.timeText)
        assertEquals(7L, slot.eventId)
        assertEquals(listOf(now to now + 24.hours.inWholeMilliseconds), source.queries)
    }

    @Test
    fun anEventStartingRightNowShowsAsStartingNow() {
        source.events = listOf(event(begin = now + 30_000L))

        val slot = imminent().slotAt(now) as GlanceSlot.CalendarEvent

        assertEquals("starting now", slot.timeText)
    }

    @Test
    fun aRunningEventShowsItsTimeRangeAndOutranksWhatStartsSoon() {
        source.events = listOf(
            event(title = "Soon", begin = now + 10.minutes.inWholeMilliseconds),
            event(
                title = "Running",
                begin = now - 1.hours.inWholeMilliseconds,
                end = now + 30.minutes.inWholeMilliseconds,
            ),
        )

        val slot = imminent().slotAt(now) as GlanceSlot.CalendarEvent

        assertEquals("Running", slot.title)
        assertEquals("13:05–14:35", slot.timeText)
    }

    @Test
    fun aLaterEventWithinADayShowsItsStartTime() {
        source.events = listOf(event(begin = moment(12, 16, 30)))

        val slot = later().slotAt(now) as GlanceSlot.CalendarEvent

        assertEquals("16:30", slot.timeText)
        assertNull(imminent().slotAt(now))
    }

    @Test
    fun anEventBeyondADayIsOutsideTheWindow() {
        source.events = listOf(event(begin = now + 25.hours.inWholeMilliseconds))

        assertNull(later().slotAt(now))
        assertNull(imminent().slotAt(now))
    }

    @Test
    fun anEventThatAlreadyEndedDoesNotShow() {
        source.events = listOf(
            event(begin = now - 2.hours.inWholeMilliseconds, end = now - 1.hours.inWholeMilliseconds),
        )

        assertNull(imminent().slotAt(now))
    }

    @Test
    fun anAllDayEventIsSkippedForTheNextTimedOne() {
        source.events = listOf(
            event(title = "Holiday", begin = moment(12, 0), end = moment(13, 0), allDay = true),
            event(title = "Dentist", begin = moment(12, 16, 30)),
        )

        assertEquals("Dentist", (later().slotAt(now) as GlanceSlot.CalendarEvent).title)
    }

    @Test
    fun onlyAnAllDayEventLeavesTheSlotToTheLaterRules() {
        source.events = listOf(event(title = "Holiday", begin = moment(12, 0), end = moment(13, 0), allDay = true))

        assertNull(imminent().slotAt(now))
        assertNull(later().slotAt(now))
    }

    @Test
    fun anAllDayEventRunningTodayShowsItsTitleAlone() {
        source.events = listOf(holiday(firstDay = 10, dayAfterLast = 15))

        val slot = allDay().slotAt(now) as GlanceSlot.CalendarEvent

        assertEquals("Holiday", slot.title)
        assertNull(slot.timeText)
    }

    @Test
    fun anAllDayEventOfAnotherDayDoesNotShow() {
        source.events = listOf(holiday(firstDay = 11, dayAfterLast = 12), holiday(firstDay = 13, dayAfterLast = 14))

        assertNull(allDay().slotAt(now))
    }

    @Test
    fun aTimedEventOutranksAnAllDayOne() {
        source.events = listOf(holiday(firstDay = 12, dayAfterLast = 13), event(begin = moment(12, 16, 30)))

        assertEquals("Dentist", slots().eventAt(now)?.title)
    }

    @Test
    fun aDeclinedOrCancelledEventIsSkipped() {
        source.events = listOf(
            event(title = "Declined", begin = now + 5.minutes.inWholeMilliseconds, declined = true),
            event(
                title = "Cancelled",
                begin = now + 10.minutes.inWholeMilliseconds,
                cancelled = true,
            ),
            event(title = "Kept", begin = now + 20.minutes.inWholeMilliseconds),
        )

        assertEquals("Kept", (imminent().slotAt(now) as GlanceSlot.CalendarEvent).title)
    }

    @Test
    fun theEarliestStartWinsAndItsTitleBreaksATie() {
        source.events = listOf(
            event(title = "Later", begin = now + 20.minutes.inWholeMilliseconds),
            event(title = "Beta", begin = now + 10.minutes.inWholeMilliseconds),
            event(title = "Alpha", begin = now + 10.minutes.inWholeMilliseconds),
        )

        assertEquals("Alpha", (imminent().slotAt(now) as GlanceSlot.CalendarEvent).title)
    }

    @Test
    fun withoutThePermissionNothingIsReadAndThePromptShows() {
        access.grantedState = false
        source.events = listOf(event(begin = now + 10.minutes.inWholeMilliseconds))

        assertNull(imminent().slotAt(now))
        assertNull(later().slotAt(now))
        assertTrue(source.queries.isEmpty())
        assertEquals(GlanceSlot.CalendarPrompt, prompt().slotAt(now))
    }

    @Test
    fun nextEventOffHidesEventsAndThePrompt() {
        val off = FakeMutableGlancePreferences(nextEvent = false)
        access.grantedState = false
        source.events = listOf(event(begin = now + 10.minutes.inWholeMilliseconds))

        assertNull(
            NextCalendarSlotRule(
                source,
                access,
                CalendarEventText(context, timeText),
                NextCalendarSlotRule.Window.Imminent,
                off,
            ).slotAt(now),
        )
        assertNull(CalendarPromptSlotRule(access, off).slotAt(now))
        assertTrue(source.queries.isEmpty())
    }

    @Test
    fun aDismissedPromptStaysHidden() {
        access.grantedState = false
        access.dismissPrompt()

        assertNull(prompt().slotAt(now))
        assertNull(slots().slotAt(now))
    }

    @Test
    fun aGrantedPermissionHidesThePrompt() {
        assertNull(prompt().slotAt(now))
    }

    @Test
    fun anEventKeepsItsOwnLineBesideAnAlarm() {
        alarm.trigger = now + 4.hours.inWholeMilliseconds
        source.events = listOf(event(begin = moment(12, 16, 30)))

        assertEquals(GlanceSlot.Alarm(time = "18:05"), slots().slotAt(now))
        assertEquals("Dentist", slots().eventAt(now)?.title)
    }

    @Test
    fun anAllDayEventStaysWhileTheBatteryShows() {
        battery.snapshot = BatterySnapshot(percent = 68, isCharging = true, isPowerSave = false)
        source.events = listOf(holiday(firstDay = 12, dayAfterLast = 13))

        assertEquals(GlanceSlot.Battery(percent = 68, kind = GlanceSlot.Battery.Kind.Charging), slots().slotAt(now))
        assertEquals("Holiday", slots().eventAt(now)?.title)
    }

    @Test
    fun thePromptIsTheLastResortWhenNothingElseQualifies() {
        access.grantedState = false

        assertEquals(GlanceSlot.CalendarPrompt, slots().slotAt(now))
    }

    @Test
    fun anEventTitleIsNeverPrinted() {
        val snapshot = event(title = "Secret dentist appointment", begin = now)

        assertFalse(snapshot.toString().contains("Secret"))
        assertFalse(slotAt(now, snapshot).toString().contains("Secret"))
    }

    @Test
    @Config(qualifiers = "cs-rCZ")
    fun theCzechRelativeTimeFollowsThePluralRules() {
        val czechContext: Context = ApplicationProvider.getApplicationContext()
        val czechText = CalendarEventText(czechContext, GlanceTimeText(czechContext))
        source.events = listOf(event(begin = now + 2.minutes.inWholeMilliseconds))

        val rule = NextCalendarSlotRule(
            source,
            access,
            czechText,
            NextCalendarSlotRule.Window.Imminent,
            preferences,
        )
        val czechSlot = rule.slotAt(now) as GlanceSlot.CalendarEvent

        assertEquals("za 2 minuty", czechSlot.timeText)
        assertEquals(
            "za 5 minut",
            czechText.whenText(
                now,
                now + 5.minutes.inWholeMilliseconds,
                now + 65.minutes.inWholeMilliseconds,
            ),
        )
        assertEquals(
            "za 1 minutu",
            czechText.whenText(
                now,
                now + 1.minutes.inWholeMilliseconds,
                now + 61.minutes.inWholeMilliseconds,
            ),
        )
    }

    private fun slotAt(at: Long, snapshot: CalendarEventSnapshot): GlanceSlot.CalendarEvent {
        source.events = listOf(snapshot)
        return imminent().slotAt(at) as GlanceSlot.CalendarEvent
    }

    private companion object {
        fun moment(day: Int, hour: Int, minute: Int = 0): Long = Calendar.getInstance().apply {
            clear()
            set(2026, Calendar.DECEMBER, day, hour, minute)
        }.timeInMillis
    }
}
