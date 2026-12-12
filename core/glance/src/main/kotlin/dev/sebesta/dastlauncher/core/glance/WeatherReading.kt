package dev.sebesta.dastlauncher.core.glance

import java.time.Instant

/** Weather snapshot the caller already received from an installed provider. This module never fetches it. */
data class WeatherReading(
    val updatedAt: Instant,
)
