package dev.sebesta.dastlauncher.feature.home.arbiter

internal data class ArbiterTransition(
    val state: ArbiterState,
    val effects: List<ArbiterEffect> = emptyList(),
)
