package dev.sebesta.dastlauncher.feature.glance.weather

import dev.sebesta.dastlauncher.core.model.WeatherSnapshot

data class AcceptedWeather(
    val snapshot: WeatherSnapshot,
    val providerPackage: String?,
)
