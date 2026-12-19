package dev.sebesta.dastlauncher.feature.glance.domain

internal data class GlanceHeaderContent(
    val dateLine: DateLine,
    val weather: WeatherVisibility,
    val slot: AdaptiveSlot,
)
