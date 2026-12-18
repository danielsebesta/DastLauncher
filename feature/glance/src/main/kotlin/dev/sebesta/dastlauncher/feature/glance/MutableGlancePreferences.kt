package dev.sebesta.dastlauncher.feature.glance

import dev.sebesta.dastlauncher.feature.glance.domain.BatteryMode
import kotlinx.coroutines.flow.StateFlow

/** Glance preferences that the menu sheet, settings and backup import can change. */
interface MutableGlancePreferences : GlancePreferences {
    val changes: StateFlow<GlancePreferences>

    suspend fun setNextEvent(on: Boolean)

    suspend fun setNextAlarm(on: Boolean)

    suspend fun setShowRunningTimer(on: Boolean)

    suspend fun setWeather(on: Boolean)

    suspend fun setBatteryMode(mode: BatteryMode)

    suspend fun setBatteryPercentage(on: Boolean)

    suspend fun setClockStyle(style: GlanceClockStyle)

    suspend fun setDotMatrixOptions(options: DotMatrixClockOptions)

    suspend fun setClockTapAction(action: GlanceTapAction)

    suspend fun setDateTapAction(action: GlanceTapAction)
}
