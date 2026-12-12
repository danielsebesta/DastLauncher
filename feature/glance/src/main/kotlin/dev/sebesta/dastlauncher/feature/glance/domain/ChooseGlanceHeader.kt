package dev.sebesta.dastlauncher.feature.glance.domain

import java.time.Duration
import kotlin.comparisons.compareBy

private const val IMMINENT_MINUTES = 30L
private const val ALARM_HOURS = 12L
private const val CALENDAR_HOURS = 24L
private const val WEATHER_FRESH_HOURS = 6L
private const val LOW_BATTERY_PERCENT = 20

private val imminentWindow: Duration = Duration.ofMinutes(IMMINENT_MINUTES)
private val alarmWindow: Duration = Duration.ofHours(ALARM_HOURS)
private val calendarWindow: Duration = Duration.ofHours(CALENDAR_HOURS)
private val weatherFreshFor: Duration = Duration.ofHours(WEATHER_FRESH_HOURS)

/**
 * Chooses the date line, weather chip, and adaptive slot from facts the caller has already loaded.
 * Wallpaper contrast, colours, and type are not part of the result.
 */
internal fun chooseGlanceHeader(facts: GlanceFacts): GlanceHeaderContent = GlanceHeaderContent(
    dateLine = dateLine(facts),
    weather = weatherVisibility(facts),
    slot = adaptiveSlot(facts),
)

private fun dateLine(facts: GlanceFacts): DateLine {
    val timer = facts.readings.runningTimer ?: return DateLine.Date
    // Notification access is not requested from the header, so a timer fact is ignored until the caller has it.
    val enabled = facts.preferences.showRunningTimer && facts.readings.notificationAccessEnabled
    val active = timer.ringing || timer.endsAt.isAfter(facts.now)
    return if (enabled && active) {
        DateLine.Timer(ringing = timer.ringing, endsAt = timer.endsAt)
    } else {
        DateLine.Date
    }
}

private fun weatherVisibility(facts: GlanceFacts): WeatherVisibility {
    val provider = facts.readings.weather
    // No provider result means weather stays off; this package does not fetch it.
    return if (!facts.preferences.weather || provider == null) {
        WeatherVisibility.Off
    } else {
        when (provider) {
            WeatherProviderResult.NoSupportedApp -> WeatherVisibility.NoSupportedApp

            WeatherProviderResult.Missing -> WeatherVisibility.Missing

            is WeatherProviderResult.Available ->
                if (provider.reading.updatedAt.plus(weatherFreshFor).isBefore(facts.now)) {
                    WeatherVisibility.Stale
                } else {
                    WeatherVisibility.Shown(provider.reading)
                }
        }
    }
}

// Line 3 holds one item. The permission card is that item whenever Next event is on and the calendar
// permission is missing, so Allow and Turn off stay reachable even if an alarm or the battery also qualify.
private fun adaptiveSlot(facts: GlanceFacts): AdaptiveSlot = if (
    facts.preferences.nextEvent && !facts.calendar.permissionGranted
) {
    AdaptiveSlot.CalendarPermissionMissing
} else {
    nextEvent(facts, EventWindow.Imminent)
        ?: alarmSlot(facts)
        ?: batterySlot(facts)
        ?: nextEvent(facts, EventWindow.Later)
        ?: nextEvent(facts, EventWindow.AllDay)
        ?: AdaptiveSlot.Empty
}

private fun nextEvent(facts: GlanceFacts, window: EventWindow): AdaptiveSlot? {
    val match = selectableEvents(facts)
        .filter { it.fits(facts, window) }
        .minWithOrNull(compareBy<CalendarOccurrence> { it.start }.thenBy { it.title }.thenBy { it.id })
    val prominence = when (window) {
        EventWindow.Imminent -> EventProminence.Imminent
        EventWindow.Later -> EventProminence.Later
        EventWindow.AllDay -> EventProminence.AllDay
    }
    return match?.let { AdaptiveSlot.Event(occurrence = it, prominence = prominence) }
}

private fun selectableEvents(facts: GlanceFacts): List<CalendarOccurrence> = if (
    !facts.preferences.nextEvent || !facts.calendar.permissionGranted
) {
    emptyList()
} else {
    facts.calendar.events.filter { event ->
        !event.cancelled &&
            !event.declined &&
            event.endExclusive.isAfter(event.start) &&
            event.endExclusive.isAfter(facts.now)
    }
}

private fun CalendarOccurrence.fits(facts: GlanceFacts, window: EventWindow): Boolean {
    val imminentDeadline = facts.now.plus(imminentWindow)
    val calendarDeadline = facts.now.plus(calendarWindow)
    return when (window) {
        EventWindow.Imminent -> !allDay && !start.isAfter(imminentDeadline)

        EventWindow.Later -> !allDay && start.isAfter(imminentDeadline) && !start.isAfter(calendarDeadline)

        EventWindow.AllDay -> {
            val today = facts.now.atZone(facts.zone).toLocalDate()
            val firstDay = start.atZone(facts.zone).toLocalDate()
            val endDay = endExclusive.atZone(facts.zone).toLocalDate()
            allDay && !today.isBefore(firstDay) && today.isBefore(endDay)
        }
    }
}

private fun alarmSlot(facts: GlanceFacts): AdaptiveSlot? {
    val alarm = facts.readings.nextAlarm ?: return null
    val latest = facts.now.plus(alarmWindow)
    val inWindow = !alarm.triggerAt.isBefore(facts.now) && !alarm.triggerAt.isAfter(latest)
    return if (facts.preferences.nextAlarm && inWindow) {
        AdaptiveSlot.Alarm(triggerAt = alarm.triggerAt)
    } else {
        null
    }
}

private fun batterySlot(facts: GlanceFacts): AdaptiveSlot? {
    val state = facts.readings.battery
    // Saver is the mode the device is in. On power, including full, outranks a low percent.
    val alert = when {
        state.saver -> BatteryCondition.Saver
        state.power != PowerConnection.Unplugged -> BatteryCondition.Charging
        state.percent <= LOW_BATTERY_PERCENT -> BatteryCondition.Low
        else -> null
    }
    val condition = when (facts.preferences.batteryMode) {
        BatteryMode.Off -> null
        BatteryMode.Smart -> alert
        BatteryMode.Always -> alert ?: BatteryCondition.Percent
    }
    return condition?.let { AdaptiveSlot.Battery(condition = it, percent = state.percent) }
}

private enum class EventWindow {
    Imminent,
    Later,
    AllDay,
}
