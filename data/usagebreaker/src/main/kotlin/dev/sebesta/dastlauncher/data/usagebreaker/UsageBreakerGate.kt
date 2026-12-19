package dev.sebesta.dastlauncher.data.usagebreaker

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.ProfileKind

enum class UsageBreakerDecision {
    LaunchNow,

    ShowPause,
}

object UsageBreakerGate {
    fun decide(entry: AppEntry, flaggedApps: Set<AppEntryId>): UsageBreakerDecision =
        if (entry.profileKind != ProfileKind.Private && entry.id in flaggedApps) {
            UsageBreakerDecision.ShowPause
        } else {
            UsageBreakerDecision.LaunchNow
        }
}
