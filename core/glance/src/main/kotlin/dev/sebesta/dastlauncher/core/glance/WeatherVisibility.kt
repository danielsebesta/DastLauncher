package dev.sebesta.dastlauncher.core.glance

/** Whether the inline weather chip is shown. Stale and missing readings are omitted from the header. */
sealed interface WeatherVisibility {
    data object Off : WeatherVisibility

    data object NoSupportedApp : WeatherVisibility

    data object Missing : WeatherVisibility

    data object Stale : WeatherVisibility

    data class Shown(
        val reading: WeatherReading,
    ) : WeatherVisibility
}
