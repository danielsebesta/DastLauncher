package dev.sebesta.dastlauncher.feature.glance.domain

/** What the caller found when weather is enabled. Absent from [GlanceReadings] means weather stays off. */
internal sealed interface WeatherProviderResult {
    data object NoSupportedApp : WeatherProviderResult

    data object Missing : WeatherProviderResult

    data class Available(
        val reading: WeatherReading,
    ) : WeatherProviderResult
}
