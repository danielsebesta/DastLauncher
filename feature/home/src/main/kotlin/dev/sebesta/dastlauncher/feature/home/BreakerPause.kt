package dev.sebesta.dastlauncher.feature.home

import androidx.compose.runtime.Immutable
import dev.sebesta.dastlauncher.feature.usagebreaker.PauseReason

@Immutable
data class BreakerPause(
    val appLabel: String,
    val reason: PauseReason = PauseReason.OpenApp,
)
