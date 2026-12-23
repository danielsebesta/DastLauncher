package dev.sebesta.dastlauncher.core.ui.rail

data class RailTransition(
    val state: RailState,
    val effects: List<RailEffect> = emptyList(),
)
