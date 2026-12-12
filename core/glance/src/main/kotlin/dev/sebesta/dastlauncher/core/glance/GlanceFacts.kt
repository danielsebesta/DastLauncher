package dev.sebesta.dastlauncher.core.glance

import java.time.Instant
import java.time.ZoneId

/**
 * Everything the header decision needs, already loaded by the caller.
 * The clock, calendar provider, alarm manager, battery, and weather provider stay outside this module.
 */
data class GlanceFacts(
    val now: Instant,
    val zone: ZoneId,
    val readings: GlanceReadings,
    val preferences: GlancePreferences = GlancePreferences(),
    val calendar: CalendarFacts = CalendarFacts(),
)
