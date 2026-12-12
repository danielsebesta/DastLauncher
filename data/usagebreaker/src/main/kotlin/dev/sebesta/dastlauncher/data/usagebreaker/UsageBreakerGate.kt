package dev.sebesta.dastlauncher.data.usagebreaker

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.ProfileKind

/** What the launch path should do with a tapped app. */
enum class UsageBreakerDecision {
    /** Open the app at once: it is not flagged, or it must never be paused (Private Space). */
    LaunchNow,

    /** Show the pause screen first; the app opens only when the user chooses "Open anyway". */
    ShowPause,
}

/** The one gating rule for the usage breaker, shared by the launch path and its tests. */
object UsageBreakerGate {
    fun decide(entry: AppEntry, flaggedApps: Set<AppEntryId>): UsageBreakerDecision =
        if (entry.profileKind != ProfileKind.Private && entry.id in flaggedApps) {
            UsageBreakerDecision.ShowPause
        } else {
            UsageBreakerDecision.LaunchNow
        }
}
