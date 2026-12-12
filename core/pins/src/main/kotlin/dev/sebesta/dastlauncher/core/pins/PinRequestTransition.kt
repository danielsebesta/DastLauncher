package dev.sebesta.dastlauncher.core.pins

data class PinRequestTransition(
    val state: PinRequestsState,
    val effects: List<PinRequestEffect> = emptyList(),
)
