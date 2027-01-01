package dev.sebesta.dastlauncher.feature.usagebreaker

import androidx.compose.runtime.Immutable
import dev.sebesta.dastlauncher.feature.usagebreaker.logic.BreathPhase

@Immutable
data class UsageBreakerUiState(
    val appLabel: String,
    val remainingSeconds: Int,
    val progress: Float,
    val canOpenAnyway: Boolean,
    val breathPhase: BreathPhase,
    val breathScale: Float,
    val reason: PauseReason = PauseReason.OpenApp,
)
