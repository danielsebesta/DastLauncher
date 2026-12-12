package dev.sebesta.dastlauncher.feature.glance.domain

import org.junit.Test

class ChooseGlanceHeaderTest {
    @Test
    fun restingStatesFromTheSpecTable() {
        with(GlanceHeaderFixture) {
            assertHeader("normal idle", facts(), header())
            assertHeader(
                "normal idle with fresh weather",
                facts(
                    preferences = weatherOn,
                    readings = sources(weather = WeatherProviderResult.Available(freshReading)),
                ),
                header(weather = WeatherVisibility.Shown(freshReading)),
            )
            assertHeader(
                "running timer replaces the date and keeps the slot",
                facts(
                    readings = sources(
                        nextAlarm = alarmSoon,
                        notificationAccessEnabled = true,
                        runningTimer = countingTimer,
                    ),
                ),
                header(
                    dateLine = DateLine.Timer(ringing = false, endsAt = countingTimer.endsAt),
                    slot = AdaptiveSlot.Alarm(alarmSoon.triggerAt),
                ),
            )
            assertHeader(
                "calendar permission missing while next event is on",
                facts(
                    preferences = eventsOn,
                    calendar = CalendarFacts(permissionGranted = false, events = listOf(imminent)),
                    readings = sources(nextAlarm = alarmSoon),
                ),
                header(slot = AdaptiveSlot.CalendarPermissionMissing),
            )
        }
    }

    @Test
    fun weatherAndNonSlotStatesFromTheSpecTable() {
        with(GlanceHeaderFixture) {
            assertHeader(
                "weather enabled with no supported app",
                facts(
                    preferences = weatherOn,
                    readings = sources(weather = WeatherProviderResult.NoSupportedApp),
                ),
                header(weather = WeatherVisibility.NoSupportedApp),
            )
            assertHeader(
                "weather enabled but missing",
                facts(
                    preferences = weatherOn,
                    readings = sources(weather = WeatherProviderResult.Missing),
                ),
                header(weather = WeatherVisibility.Missing),
            )
            assertHeader(
                "weather enabled but stale",
                facts(
                    preferences = eventsAndWeather,
                    calendar = CalendarFacts(permissionGranted = true, events = listOf(laterToday)),
                    readings = sources(weather = WeatherProviderResult.Available(staleReading)),
                ),
                header(
                    weather = WeatherVisibility.Stale,
                    slot = AdaptiveSlot.Event(laterToday, EventProminence.Later),
                ),
            )
            // The snackbar is the result of a failed tap, so the slot stays the idle header.
            assertHeader("tap target app uninstalled", facts(), header())
            // Scrim and colours are decided outside this package, so contrast is not an input.
            assertHeader("contrast below 4.5:1", facts(), header())
        }
    }

    @Test
    fun imminentEventOutranksAlarmAndBattery() {
        with(GlanceHeaderFixture) {
            assertHeader(
                "imminent event over an alarm and charging",
                facts(
                    preferences = eventsOn,
                    calendar = CalendarFacts(
                        permissionGranted = true,
                        events = listOf(laterToday, todayAllDay, imminent),
                    ),
                    readings = sources(battery = chargingBattery, nextAlarm = alarmInSixHours),
                ),
                header(slot = AdaptiveSlot.Event(imminent, EventProminence.Imminent)),
            )
            assertHeader(
                "ongoing event over a later imminent one",
                facts(
                    preferences = eventsOn,
                    calendar = CalendarFacts(permissionGranted = true, events = listOf(soonUpcoming, ongoing)),
                ),
                header(slot = AdaptiveSlot.Event(ongoing, EventProminence.Imminent)),
            )
            assertHeader(
                "alarm over charging when no imminent event qualifies",
                facts(readings = sources(battery = chargingBattery, nextAlarm = alarmSoon)),
                header(slot = AdaptiveSlot.Alarm(alarmSoon.triggerAt)),
            )
            assertHeader(
                "alarm eighteen hours away yields to charging",
                facts(readings = sources(battery = chargingBattery, nextAlarm = alarmTooFar)),
                header(slot = AdaptiveSlot.Battery(BatteryCondition.Charging, chargingBattery.percent)),
            )
            assertHeader(
                "charging over a later event",
                facts(
                    preferences = eventsOn,
                    calendar = CalendarFacts(permissionGranted = true, events = listOf(laterToday)),
                    readings = sources(battery = chargingBattery),
                ),
                header(slot = AdaptiveSlot.Battery(BatteryCondition.Charging, chargingBattery.percent)),
            )
        }
    }

    @Test
    fun laterEventAllDayAndAlwaysBattery() {
        with(GlanceHeaderFixture) {
            assertHeader(
                "later event over an all-day event",
                facts(
                    preferences = eventsOn,
                    calendar = CalendarFacts(permissionGranted = true, events = listOf(todayAllDay, laterToday)),
                ),
                header(slot = AdaptiveSlot.Event(laterToday, EventProminence.Later)),
            )
            assertHeader(
                "all-day event when nothing outranks it",
                facts(
                    preferences = eventsOn,
                    calendar = CalendarFacts(
                        permissionGranted = true,
                        events = listOf(yesterdayAllDay, tomorrowAllDay, todayAllDay),
                    ),
                ),
                header(slot = AdaptiveSlot.Event(todayAllDay, EventProminence.AllDay)),
            )
            assertHeader(
                "low battery over an all-day event",
                facts(
                    preferences = eventsOn,
                    calendar = CalendarFacts(permissionGranted = true, events = listOf(todayAllDay)),
                    readings = sources(battery = lowBattery),
                ),
                header(slot = AdaptiveSlot.Battery(BatteryCondition.Low, lowBattery.percent)),
            )
            assertHeader(
                "always-on battery over a later event",
                facts(
                    preferences = eventsOnBatteryAlways,
                    calendar = CalendarFacts(permissionGranted = true, events = listOf(laterToday, todayAllDay)),
                ),
                header(slot = AdaptiveSlot.Battery(BatteryCondition.Percent, calmBattery.percent)),
            )
        }
    }

    @Test
    fun freshInstallExclusionsAndSwitches() {
        with(GlanceHeaderFixture) {
            assertHeader(
                "fresh install shows charging and no permission card",
                facts(readings = sources(battery = chargingBattery)),
                header(slot = AdaptiveSlot.Battery(BatteryCondition.Charging, chargingBattery.percent)),
            )
            assertHeader(
                "fresh install prefers an alarm inside twelve hours over low battery",
                facts(readings = sources(battery = lowBattery, nextAlarm = alarmSoon)),
                header(slot = AdaptiveSlot.Alarm(alarmSoon.triggerAt)),
            )
            assertHeader(
                "turning next event off drops the permission card",
                facts(
                    calendar = CalendarFacts(permissionGranted = false),
                    readings = sources(nextAlarm = alarmSoon),
                ),
                header(slot = AdaptiveSlot.Alarm(alarmSoon.triggerAt)),
            )
            assertHeader(
                "next event off ignores a loaded imminent event",
                facts(
                    calendar = CalendarFacts(permissionGranted = true, events = listOf(imminent)),
                    readings = sources(nextAlarm = alarmSoon),
                ),
                header(slot = AdaptiveSlot.Alarm(alarmSoon.triggerAt)),
            )
            assertHeader(
                "declined and cancelled events are skipped",
                facts(
                    preferences = eventsOn,
                    calendar = CalendarFacts(permissionGranted = true, events = listOf(declined, cancelled)),
                    readings = sources(nextAlarm = alarmSoon),
                ),
                header(slot = AdaptiveSlot.Alarm(alarmSoon.triggerAt)),
            )
            assertHeader(
                "event that has ended is skipped",
                facts(
                    preferences = eventsOnBatteryOff,
                    calendar = CalendarFacts(permissionGranted = true, events = listOf(ended)),
                ),
                header(),
            )
        }
    }

    @Test
    fun eventWindows() {
        with(GlanceHeaderFixture) {
            assertHeader(
                "start exactly thirty minutes away is imminent",
                facts(
                    preferences = eventsOnBatteryOff,
                    calendar = CalendarFacts(permissionGranted = true, events = listOf(exactlyImminent)),
                ),
                header(slot = AdaptiveSlot.Event(exactlyImminent, EventProminence.Imminent)),
            )
            assertHeader(
                "start just after thirty minutes is a later event",
                facts(
                    preferences = eventsOnBatteryOff,
                    calendar = CalendarFacts(permissionGranted = true, events = listOf(justAfterImminent)),
                ),
                header(slot = AdaptiveSlot.Event(justAfterImminent, EventProminence.Later)),
            )
            assertHeader(
                "timed event inside twenty-four hours is later",
                facts(
                    preferences = eventsOnBatteryOff,
                    calendar = CalendarFacts(permissionGranted = true, events = listOf(withinDay)),
                ),
                header(slot = AdaptiveSlot.Event(withinDay, EventProminence.Later)),
            )
            assertHeader(
                "timed event exactly twenty-four hours away is later",
                facts(
                    preferences = eventsOnBatteryOff,
                    calendar = CalendarFacts(permissionGranted = true, events = listOf(exactlyDay)),
                ),
                header(slot = AdaptiveSlot.Event(exactlyDay, EventProminence.Later)),
            )
            assertHeader(
                "timed event beyond twenty-four hours is omitted",
                facts(
                    preferences = eventsOnBatteryOff,
                    calendar = CalendarFacts(permissionGranted = true, events = listOf(beyondDay)),
                ),
                header(),
            )
            assertHeader(
                "long event still in progress is imminent",
                facts(
                    preferences = eventsOnBatteryOff,
                    calendar = CalendarFacts(permissionGranted = true, events = listOf(longOngoing)),
                ),
                header(slot = AdaptiveSlot.Event(longOngoing, EventProminence.Imminent)),
            )
        }
    }

    @Test
    fun alarmWindow() {
        with(GlanceHeaderFixture) {
            assertHeader(
                "alarm exactly twelve hours away is shown",
                facts(preferences = batteryOff, readings = sources(nextAlarm = alarmInTwelveHours)),
                header(slot = AdaptiveSlot.Alarm(alarmInTwelveHours.triggerAt)),
            )
            assertHeader(
                "alarm just past twelve hours is omitted",
                facts(readings = sources(nextAlarm = alarmJustOutside)),
                header(),
            )
            assertHeader(
                "alarm due now is shown",
                facts(preferences = batteryOff, readings = sources(nextAlarm = alarmNow)),
                header(slot = AdaptiveSlot.Alarm(alarmNow.triggerAt)),
            )
            assertHeader(
                "alarm already past yields to charging",
                facts(readings = sources(battery = chargingBattery, nextAlarm = alarmJustPast)),
                header(slot = AdaptiveSlot.Battery(BatteryCondition.Charging, chargingBattery.percent)),
            )
        }
    }

    @Test
    fun batteryConditions() {
        with(GlanceHeaderFixture) {
            assertHeader(
                "battery at twenty percent is low",
                facts(readings = sources(battery = exactLowBattery)),
                header(slot = AdaptiveSlot.Battery(BatteryCondition.Low, exactLowBattery.percent)),
            )
            assertHeader(
                "battery at twenty-one percent stays hidden in smart mode",
                facts(readings = sources(battery = aboveLowBattery)),
                header(),
            )
            assertHeader(
                "full on power counts as charging",
                facts(readings = sources(battery = fullOnPower)),
                header(slot = AdaptiveSlot.Battery(BatteryCondition.Charging, fullOnPower.percent)),
            )
            assertHeader(
                "full and unplugged stays hidden in smart mode",
                facts(readings = sources(battery = fullUnplugged)),
                header(),
            )
            assertHeader(
                "battery saver wins over charging",
                facts(readings = sources(battery = saverWhileCharging)),
                header(slot = AdaptiveSlot.Battery(BatteryCondition.Saver, saverWhileCharging.percent)),
            )
            assertHeader(
                "low battery that is charging is shown as charging",
                facts(readings = sources(battery = lowWhileCharging)),
                header(slot = AdaptiveSlot.Battery(BatteryCondition.Charging, lowWhileCharging.percent)),
            )
            assertHeader(
                "battery mode off hides a charging low battery",
                facts(preferences = batteryOff, readings = sources(battery = lowWhileCharging)),
                header(),
            )
            assertHeader(
                "alarm switch off hides an alarm inside the window",
                facts(
                    preferences = alarmOff,
                    readings = sources(battery = chargingBattery, nextAlarm = alarmSoon),
                ),
                header(slot = AdaptiveSlot.Battery(BatteryCondition.Charging, chargingBattery.percent)),
            )
        }
    }

    @Test
    fun localDayAndWeatherFreshness() {
        with(GlanceHeaderFixture) {
            assertHeader(
                "same-start all-day events break the tie by title",
                facts(
                    preferences = eventsOnBatteryOff,
                    calendar = CalendarFacts(permissionGranted = true, events = listOf(betaAllDay, alphaAllDay)),
                ),
                header(slot = AdaptiveSlot.Event(alphaAllDay, EventProminence.AllDay)),
            )
            assertHeader(
                "all-day follows the zone's local date",
                facts(
                    at = justAfterPragueMidnight,
                    preferences = eventsOnBatteryOff,
                    calendar = CalendarFacts(
                        permissionGranted = true,
                        events = listOf(todayAllDay, tomorrowAllDay),
                    ),
                ),
                header(slot = AdaptiveSlot.Event(tomorrowAllDay, EventProminence.AllDay)),
            )
            assertHeader(
                "weather switch off ignores a fresh reading",
                facts(readings = sources(weather = WeatherProviderResult.Available(freshReading))),
                header(),
            )
            assertHeader(
                "weather switch on without a provider result stays off",
                facts(preferences = weatherOn),
                header(),
            )
            assertHeader(
                "weather updated exactly six hours ago is fresh",
                facts(
                    preferences = weatherOn,
                    readings = sources(weather = WeatherProviderResult.Available(exactlyFreshReading)),
                ),
                header(weather = WeatherVisibility.Shown(exactlyFreshReading)),
            )
        }
    }

    @Test
    fun timerLine() {
        with(GlanceHeaderFixture) {
            assertHeader(
                "running timer keeps a fresh weather chip",
                facts(
                    preferences = weatherOn,
                    readings = sources(
                        notificationAccessEnabled = true,
                        runningTimer = countingTimer,
                        weather = WeatherProviderResult.Available(freshReading),
                    ),
                ),
                header(
                    dateLine = DateLine.Timer(ringing = false, endsAt = countingTimer.endsAt),
                    weather = WeatherVisibility.Shown(freshReading),
                ),
            )
            assertHeader(
                "timer without notification access stays on the date",
                facts(readings = sources(notificationAccessEnabled = false, runningTimer = countingTimer)),
                header(),
            )
            assertHeader(
                "timer switch off stays on the date",
                facts(
                    preferences = timerOff,
                    readings = sources(notificationAccessEnabled = true, runningTimer = countingTimer),
                ),
                header(),
            )
            assertHeader(
                "expired timer that is not ringing stays on the date",
                facts(readings = sources(notificationAccessEnabled = true, runningTimer = expiredTimer)),
                header(),
            )
            assertHeader(
                "ringing timer replaces the date after its end",
                facts(readings = sources(notificationAccessEnabled = true, runningTimer = ringingTimer)),
                header(dateLine = DateLine.Timer(ringing = true, endsAt = ringingTimer.endsAt)),
            )
        }
    }
}
