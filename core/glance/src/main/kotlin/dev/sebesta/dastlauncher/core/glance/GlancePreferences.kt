package dev.sebesta.dastlauncher.core.glance

/**
 * Glance settings that change the header.
 * Defaults match the spec: next event off, alarm on, battery Smart, running timer on, weather off.
 */
data class GlancePreferences(
    val nextEvent: Boolean = false,
    val nextAlarm: Boolean = true,
    val batteryMode: BatteryMode = BatteryMode.Smart,
    val showRunningTimer: Boolean = true,
    val weather: Boolean = false,
)
