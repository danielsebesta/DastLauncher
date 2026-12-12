package dev.sebesta.dastlauncher.feature.usagebreaker

import androidx.compose.runtime.Immutable
import dev.sebesta.dastlauncher.feature.usagebreaker.logic.BreathPhase

/** Everything the pause screen shows for one pending launch. */
@Immutable
data class UsageBreakerUiState(
    val appLabel: String,
    /** Whole seconds of pause left to show. */
    val remainingSeconds: Int,
    /** 0 at the start of the pause, 1 when it is over. */
    val progress: Float,
    /** False until the countdown finishes; "Open anyway" follows it. */
    val canOpenAnyway: Boolean,
    val breathPhase: BreathPhase,
    /** Where the breathing circle sits; 1 when reduced motion keeps it still. */
    val breathScale: Float,
)
