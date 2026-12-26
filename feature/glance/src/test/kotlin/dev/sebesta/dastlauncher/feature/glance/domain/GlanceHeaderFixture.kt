package dev.sebesta.dastlauncher.feature.glance.domain

import dev.sebesta.dastlauncher.feature.glance.DefaultGlancePreferences
import dev.sebesta.dastlauncher.feature.glance.GlancePreferences
import org.junit.Assert.assertEquals
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

internal object GlanceHeaderFixture {
    val now: Instant = Instant.parse("2026-12-12T09:00:00Z")
    val justAfterPragueMidnight: Instant = Instant.parse("2026-12-12T23:30:00Z")
    val prague: ZoneId = ZoneId.of("Europe/Prague")
    val today: LocalDate = LocalDate.parse("2026-12-12")
    val tomorrow: LocalDate = today.plusDays(1)
    val yesterday: LocalDate = today.minusDays(1)
    val dayAfterTomorrow: LocalDate = today.plusDays(2)
    val oneSecond: Duration = Duration.ofSeconds(1)
    val fiveMinutes: Duration = Duration.ofMinutes(5)
    val tenMinutes: Duration = Duration.ofMinutes(10)
    val twentyMinutes: Duration = Duration.ofMinutes(20)
    val thirtyMinutes: Duration = Duration.ofMinutes(30)
    val fortyMinutes: Duration = Duration.ofMinutes(40)
    val oneHour: Duration = Duration.ofHours(1)
    val twoHours: Duration = Duration.ofHours(2)
    val fourHours: Duration = Duration.ofHours(4)
    val fiveHours: Duration = Duration.ofHours(5)
    val threeHours: Duration = Duration.ofHours(3)
    val sixHours: Duration = Duration.ofHours(6)
    val twelveHours: Duration = Duration.ofHours(12)
    val eighteenHours: Duration = Duration.ofHours(18)
    val twentyHours: Duration = Duration.ofHours(20)
    val twentyThreeHours: Duration = Duration.ofHours(23)
    val twentyFourHours: Duration = twentyThreeHours.plus(oneHour)
    val twentyFiveHours: Duration = Duration.ofHours(25)

    val calmBattery = BatteryState(percent = 80, power = PowerConnection.Unplugged, saver = false)
    val chargingBattery = BatteryState(percent = 68, power = PowerConnection.Charging, saver = false)
    val lowBattery = BatteryState(percent = 15, power = PowerConnection.Unplugged, saver = false)
    val exactLowBattery = BatteryState(percent = 20, power = PowerConnection.Unplugged, saver = false)
    val aboveLowBattery = BatteryState(percent = 21, power = PowerConnection.Unplugged, saver = false)
    val fullOnPower = BatteryState(percent = 100, power = PowerConnection.Full, saver = false)
    val fullUnplugged = BatteryState(percent = 100, power = PowerConnection.Unplugged, saver = false)
    val saverWhileCharging = BatteryState(percent = 34, power = PowerConnection.Charging, saver = true)
    val lowWhileCharging = BatteryState(percent = 15, power = PowerConnection.Charging, saver = false)

    val eventsOn = DefaultGlancePreferences(nextEvent = true)
    val eventsOnBatteryOff = DefaultGlancePreferences(nextEvent = true, batteryMode = BatteryMode.Off)
    val eventsOnBatteryAlways = DefaultGlancePreferences(nextEvent = true, batteryMode = BatteryMode.Always)
    val weatherOn = DefaultGlancePreferences(weather = true)
    val eventsAndWeather = DefaultGlancePreferences(nextEvent = true, weather = true)
    val timerOff = DefaultGlancePreferences(showRunningTimer = false)
    val batteryOff = DefaultGlancePreferences(batteryMode = BatteryMode.Off)
    val alarmOff = DefaultGlancePreferences(nextAlarm = false)

    val freshReading = WeatherReading(now)
    val exactlyFreshReading = WeatherReading(now.minus(threeHours))
    val staleReading = WeatherReading(now.minus(threeHours).minus(oneSecond))
    val countingTimer = RunningTimer(endsAt = now.plus(fiveMinutes), ringing = false)
    val expiredTimer = RunningTimer(endsAt = now.minus(oneSecond), ringing = false)
    val ringingTimer = RunningTimer(endsAt = now.minus(oneSecond), ringing = true)
    val alarmSoon = NextAlarm(now.plus(fourHours))
    val alarmInSixHours = NextAlarm(now.plus(sixHours))
    val alarmInTwelveHours = NextAlarm(now.plus(twelveHours))
    val alarmTooFar = NextAlarm(now.plus(eighteenHours))
    val alarmJustPast = NextAlarm(now.minus(oneSecond))
    val alarmNow = NextAlarm(now)
    val alarmJustOutside = NextAlarm(now.plus(twelveHours).plus(oneSecond))

    val imminent = occurrence("imminent", now.plus(twentyMinutes), now.plus(oneHour))
    val ongoing = occurrence("ongoing", now.minus(fortyMinutes), now.plus(twentyMinutes))
    val soonUpcoming = occurrence("soon", now.plus(tenMinutes), now.plus(fortyMinutes))
    val laterToday = occurrence("later", now.plus(fiveHours), now.plus(sixHours))
    val exactlyImminent = occurrence("edge-imminent", now.plus(thirtyMinutes), now.plus(oneHour))
    val justAfterImminent = occurrence(
        "just-later",
        now.plus(thirtyMinutes).plus(oneSecond),
        now.plus(twoHours),
    )
    val withinDay = occurrence("within-day", now.plus(twentyThreeHours), now.plus(twentyFourHours))
    val exactlyDay = occurrence("exactly-day", now.plus(twentyFourHours), now.plus(twentyFiveHours))
    val beyondDay = occurrence("beyond-day", now.plus(twentyFiveHours), now.plus(twentyFiveHours).plus(oneHour))
    val ended = occurrence("ended", now.minus(twoHours), now.minus(oneSecond))
    val longOngoing = occurrence("long", now.minus(twentyHours), now.plus(oneHour))
    val declined = occurrence("declined", now.plus(tenMinutes), now.plus(oneHour), declined = true)
    val cancelled = occurrence("cancelled", now.plus(tenMinutes), now.plus(oneHour), cancelled = true)
    val todayAllDay = allDay("today", today, tomorrow)
    val tomorrowAllDay = allDay("tomorrow", tomorrow, dayAfterTomorrow)
    val yesterdayAllDay = allDay("yesterday", yesterday, today)
    val alphaAllDay = allDay("Alpha", today, tomorrow)
    val betaAllDay = allDay("Beta", today, tomorrow)

    fun facts(
        readings: GlanceReadings = sources(),
        preferences: GlancePreferences = DefaultGlancePreferences(),
        calendar: CalendarFacts = CalendarFacts(),
        at: Instant = now,
        zone: ZoneId = prague,
    ): GlanceFacts = GlanceFacts(
        now = at,
        zone = zone,
        readings = readings,
        preferences = preferences,
        calendar = calendar,
    )

    fun sources(
        battery: BatteryState = calmBattery,
        nextAlarm: NextAlarm? = null,
        notificationAccessEnabled: Boolean = false,
        runningTimer: RunningTimer? = null,
        weather: WeatherProviderResult? = null,
    ): GlanceReadings = GlanceReadings(
        battery = battery,
        nextAlarm = nextAlarm,
        notificationAccessEnabled = notificationAccessEnabled,
        runningTimer = runningTimer,
        weather = weather,
    )

    fun occurrence(
        id: String,
        start: Instant,
        endExclusive: Instant,
        allDay: Boolean = false,
        cancelled: Boolean = false,
        declined: Boolean = false,
    ): CalendarOccurrence = CalendarOccurrence(
        id = id,
        title = id,
        start = start,
        endExclusive = endExclusive,
        allDay = allDay,
        cancelled = cancelled,
        declined = declined,
    )

    fun allDay(id: String, firstDay: LocalDate, lastExclusive: LocalDate): CalendarOccurrence = occurrence(
        id = id,
        start = firstDay.atStartOfDay(prague).toInstant(),
        endExclusive = lastExclusive.atStartOfDay(prague).toInstant(),
        allDay = true,
    )

    fun header(
        dateLine: DateLine = DateLine.Date,
        weather: WeatherVisibility = WeatherVisibility.Off,
        slot: AdaptiveSlot = AdaptiveSlot.Empty,
    ): GlanceHeaderContent = GlanceHeaderContent(dateLine = dateLine, weather = weather, slot = slot)

    fun assertHeader(name: String, facts: GlanceFacts, expected: GlanceHeaderContent) {
        assertEquals(name, expected, chooseGlanceHeader(facts))
    }
}
