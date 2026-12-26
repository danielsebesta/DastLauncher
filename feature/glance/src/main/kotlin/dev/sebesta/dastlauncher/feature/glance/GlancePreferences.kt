package dev.sebesta.dastlauncher.feature.glance

import dev.sebesta.dastlauncher.feature.glance.domain.BatteryMode

interface GlancePreferences {
    val clockTapAction: GlanceTapAction

    val dateTapAction: GlanceTapAction

    val nextEvent: Boolean

    val nextAlarm: Boolean

    val batteryMode: BatteryMode

    val showRunningTimer: Boolean

    val weather: Boolean

    val clockStyle: GlanceClockStyle

    val dotMatrix: DotMatrixClockOptions

    suspend fun awaitLoaded() = Unit
}
