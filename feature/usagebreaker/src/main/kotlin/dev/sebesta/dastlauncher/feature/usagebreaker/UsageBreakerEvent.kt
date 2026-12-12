package dev.sebesta.dastlauncher.feature.usagebreaker

sealed interface UsageBreakerEvent {
    /** "Open anyway": the pause is over (or skipped by the screen) and the app may open now. */
    data object OpenAnyway : UsageBreakerEvent

    /** "Not now": the app does not open; home stays as it was. */
    data object NotNow : UsageBreakerEvent
}
