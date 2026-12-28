package dev.sebesta.dastlauncher.feature.glance.preview

import dev.sebesta.dastlauncher.core.model.BluetoothDeviceIcon
import dev.sebesta.dastlauncher.core.model.WeatherCondition
import dev.sebesta.dastlauncher.core.model.WeatherSnapshot
import dev.sebesta.dastlauncher.feature.glance.GlanceSlot
import dev.sebesta.dastlauncher.feature.glance.GlanceUiState
import dev.sebesta.dastlauncher.feature.glance.bluetooth.BluetoothGlanceDevice
import dev.sebesta.dastlauncher.feature.glance.steps.StepsState
import dev.sebesta.dastlauncher.feature.glance.weather.WeatherUnit

internal object GlancePreviewData {
    val idle = GlanceUiState(clock = "14:30", date = "Sat 12 Dec")

    val weather = idle.copy(
        weather = WeatherSnapshot(
            timestampEpochMs = 0L,
            temperatureC = 8.0,
            condition = WeatherCondition.Rain,
            locationLabel = "Klatovy",
            tempMinC = 4.0,
            tempMaxC = 10.0,
            precipProbabilityPercent = 80,
        ),
        weatherUnit = WeatherUnit.Celsius,
    )

    val alarm = idle.copy(slot = GlanceSlot.Alarm(time = "07:00"))

    val nextEvent = idle.copy(
        event = GlanceSlot.CalendarEvent(
            title = "Dentist",
            timeText = "16:30",
            beginMillis = 0L,
            endMillis = 0L,
            eventId = 0L,
        ),
    )

    val calendarPrompt = idle.copy(slot = GlanceSlot.CalendarPrompt)

    val doNotDisturb = alarm.copy(doNotDisturbOn = true)

    val charging = idle.copy(slot = GlanceSlot.Battery(percent = 68, kind = GlanceSlot.Battery.Kind.Charging))

    val lowBattery = idle.copy(slot = GlanceSlot.Battery(percent = 15, kind = GlanceSlot.Battery.Kind.Low))

    val batterySaver = idle.copy(slot = GlanceSlot.Battery(percent = 34, kind = GlanceSlot.Battery.Kind.Saver))

    val mediaShown = idle.copy(mediaControlsAvailable = true, mediaControlsHidden = false)

    val mediaHidden = idle.copy(mediaControlsAvailable = true, mediaControlsHidden = true)

    private val headphones = BluetoothGlanceDevice(
        address = "",
        displayName = "Pixel Buds",
        icon = BluetoothDeviceIcon.Headphones,
        batteryPercent = 80,
        alias = null,
        manualIcon = null,
        pinned = false,
    )

    val everything = nextEvent.copy(
        doNotDisturbOn = true,
        batteryPercentOnDateLine = 97,
        bluetoothDevice = headphones,
        steps = StepsState(available = true, on = true, count = 6_240),
    )

    val longTexts = everything.copy(
        event = GlanceSlot.CalendarEvent(
            title = "Quarterly planning with the whole design team",
            timeText = "16:30",
            beginMillis = 0L,
            endMillis = 0L,
            eventId = 0L,
        ),
        bluetoothDevice = headphones.copy(displayName = "Living room speaker by the window"),
    )
}
