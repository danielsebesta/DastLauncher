package dev.sebesta.dastlauncher.feature.glance.domain

internal sealed interface WeatherVisibility {
    data object Off : WeatherVisibility

    data object NoSupportedApp : WeatherVisibility

    data object Missing : WeatherVisibility

    data object Stale : WeatherVisibility

    data class Shown(
        val reading: WeatherReading,
    ) : WeatherVisibility
}
