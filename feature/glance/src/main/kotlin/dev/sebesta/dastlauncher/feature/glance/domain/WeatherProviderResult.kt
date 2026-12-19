package dev.sebesta.dastlauncher.feature.glance.domain

internal sealed interface WeatherProviderResult {
    data object NoSupportedApp : WeatherProviderResult

    data object Missing : WeatherProviderResult

    data class Available(
        val reading: WeatherReading,
    ) : WeatherProviderResult
}
