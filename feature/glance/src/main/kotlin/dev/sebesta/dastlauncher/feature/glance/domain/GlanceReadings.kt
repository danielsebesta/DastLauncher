package dev.sebesta.dastlauncher.feature.glance.domain

/** Alarm, battery, timer, and weather facts the caller already loaded. */
internal data class GlanceReadings(
    val battery: BatteryState,
    val nextAlarm: NextAlarm? = null,
    val notificationAccessEnabled: Boolean = false,
    val runningTimer: RunningTimer? = null,
    val weather: WeatherProviderResult? = null,
)
