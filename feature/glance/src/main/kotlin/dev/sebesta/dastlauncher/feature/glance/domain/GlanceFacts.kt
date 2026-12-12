package dev.sebesta.dastlauncher.feature.glance.domain

import dev.sebesta.dastlauncher.feature.glance.DefaultGlancePreferences
import dev.sebesta.dastlauncher.feature.glance.GlancePreferences
import java.time.Instant
import java.time.ZoneId

/**
 * Everything the header decision needs, already loaded by the caller.
 * The clock, calendar provider, alarm manager, battery, and weather provider stay outside this package.
 */
internal data class GlanceFacts(
    val now: Instant,
    val zone: ZoneId,
    val readings: GlanceReadings,
    val preferences: GlancePreferences = DefaultGlancePreferences(),
    val calendar: CalendarFacts = CalendarFacts(),
)
