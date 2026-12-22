package dev.sebesta.dastlauncher.feature.settings.onboarding.wizard

import androidx.compose.runtime.Immutable

@Immutable
internal data class AccessState(
    val kind: AccessKind,
    val granted: Boolean = false,
    val decision: AccessDecision = AccessDecision.Undecided,
    val attempts: Int = 0,
    val asksInSettings: Boolean = false,
    val guide: RestrictedGuide = RestrictedGuide.NotNeeded,
) {
    val settled: Boolean get() = granted || decision == AccessDecision.NotNow

    val waiting: Boolean get() = !granted && decision == AccessDecision.Wanted
}
