package dev.sebesta.dastlauncher.feature.usagebreaker

import androidx.compose.runtime.Immutable
import dev.sebesta.dastlauncher.feature.usagebreaker.logic.BreathPhase

@Immutable
data class UsageBreakerUiState(
    val appLabel: String,
    val remainingSeconds: Int,
    val progressInSeconds: Float,
    val canOpenAnyway: Boolean,
    val breathPhase: BreathPhase,
    val reason: PauseReason = PauseReason.OpenApp,
)
