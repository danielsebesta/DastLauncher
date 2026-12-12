package dev.sebesta.dastlauncher.core.glance

/** Date line, weather chip, and adaptive slot. Colours, type, and the scrim are decided elsewhere. */
data class GlanceHeaderContent(
    val dateLine: DateLine,
    val weather: WeatherVisibility,
    val slot: AdaptiveSlot,
)
