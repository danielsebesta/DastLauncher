package dev.sebesta.dastlauncher.feature.usagebreaker

sealed interface UsageBreakerEvent {
    data object OpenAnyway : UsageBreakerEvent

    data object NotNow : UsageBreakerEvent
}
