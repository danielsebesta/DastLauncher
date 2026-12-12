package dev.sebesta.dastlauncher.core.glance

/** Alarm, battery, timer, and weather facts the caller already loaded. */
data class GlanceReadings(
    val battery: BatteryState,
    val nextAlarm: NextAlarm? = null,
    val notificationAccessEnabled: Boolean = false,
    val runningTimer: RunningTimer? = null,
    val weather: WeatherProviderResult? = null,
)
