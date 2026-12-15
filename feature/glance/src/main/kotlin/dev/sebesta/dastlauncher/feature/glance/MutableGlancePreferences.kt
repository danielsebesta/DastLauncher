package dev.sebesta.dastlauncher.feature.glance

import kotlinx.coroutines.flow.StateFlow

/** Glance preferences that the menu sheet and settings can change. */
internal interface MutableGlancePreferences : GlancePreferences {
    val changes: StateFlow<GlancePreferences>

    suspend fun setNextEvent(on: Boolean)

    suspend fun setBatteryPercentage(on: Boolean)

    suspend fun setClockStyle(style: GlanceClockStyle)

    suspend fun setClockTapAction(action: GlanceTapAction)

    suspend fun setDateTapAction(action: GlanceTapAction)
}
