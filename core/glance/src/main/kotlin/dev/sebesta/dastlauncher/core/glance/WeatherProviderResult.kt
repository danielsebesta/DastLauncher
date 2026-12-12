package dev.sebesta.dastlauncher.core.glance

/** What the caller found when weather is enabled. Absent from [GlanceReadings] means weather stays off. */
sealed interface WeatherProviderResult {
    data object NoSupportedApp : WeatherProviderResult

    data object Missing : WeatherProviderResult

    data class Available(
        val reading: WeatherReading,
    ) : WeatherProviderResult
}
