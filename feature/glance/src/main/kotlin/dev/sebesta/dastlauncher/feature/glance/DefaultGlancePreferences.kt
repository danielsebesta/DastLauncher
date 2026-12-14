package dev.sebesta.dastlauncher.feature.glance

import dev.sebesta.dastlauncher.feature.glance.domain.BatteryMode

/**
 * What the header runs with until the settings screen can change it, matching the spec defaults: both taps open
 * the system apps, the next event and weather are off, the alarm and the running timer are on, and the battery
 * is Smart.
 */
internal data class DefaultGlancePreferences(
    override val clockTapTarget: GlanceTapTarget = GlanceTapTarget.SystemDefault,
    override val dateTapTarget: GlanceTapTarget = GlanceTapTarget.SystemDefault,
    override val nextEvent: Boolean = false,
    override val nextAlarm: Boolean = true,
    override val batteryMode: BatteryMode = BatteryMode.Smart,
    override val showRunningTimer: Boolean = true,
    override val weather: Boolean = false,
    override val clockStyle: GlanceClockStyle = GlanceClockStyle.Default,
) : GlancePreferences
