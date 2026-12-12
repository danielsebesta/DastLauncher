package dev.sebesta.dastlauncher.feature.home.rail

internal data class RailTransition(
    val state: RailState,
    val effects: List<RailEffect> = emptyList(),
)
