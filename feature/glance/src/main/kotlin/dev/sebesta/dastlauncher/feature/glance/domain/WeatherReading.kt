package dev.sebesta.dastlauncher.feature.glance.domain

import java.time.Instant

/** Weather snapshot the caller already received from an installed provider. This package never fetches it. */
internal data class WeatherReading(
    val updatedAt: Instant,
)
