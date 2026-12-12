package dev.sebesta.dastlauncher.feature.glance.domain

/** Date line, weather chip, and adaptive slot. Colours, type, and the scrim are decided elsewhere. */
internal data class GlanceHeaderContent(
    val dateLine: DateLine,
    val weather: WeatherVisibility,
    val slot: AdaptiveSlot,
)
