package dev.sebesta.dastlauncher.data.shortcuts

internal data class PinRequestTransition(
    val state: PinRequestsState,
    val effects: List<PinRequestEffect> = emptyList(),
)
