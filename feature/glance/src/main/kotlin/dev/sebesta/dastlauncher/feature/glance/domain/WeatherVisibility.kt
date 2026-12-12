package dev.sebesta.dastlauncher.feature.glance.domain

/** Whether the inline weather chip is shown. Stale and missing readings are omitted from the header. */
internal sealed interface WeatherVisibility {
    data object Off : WeatherVisibility

    data object NoSupportedApp : WeatherVisibility

    data object Missing : WeatherVisibility

    data object Stale : WeatherVisibility

    data class Shown(
        val reading: WeatherReading,
    ) : WeatherVisibility
}
