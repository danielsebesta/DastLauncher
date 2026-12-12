package dev.sebesta.dastlauncher.feature.usagebreaker

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import dev.sebesta.dastlauncher.core.designsystem.motion.rememberReducedMotion
import dev.sebesta.dastlauncher.feature.usagebreaker.logic.BreakerCountdown
import kotlinx.coroutines.delay

/**
 * The stateful pause: owns the countdown clock for one pending launch and feeds [UsageBreakerScreen] from it.
 * A new [appLabel] starts a fresh countdown; leaving the composition stops the clock.
 */
@Composable
fun UsageBreakerPause(
    appLabel: String,
    onEvent: (UsageBreakerEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val reducedMotion = rememberReducedMotion()
    val countdown = remember(appLabel) { BreakerCountdown() }
    LaunchedEffect(countdown) {
        while (!countdown.isFinished) {
            delay(BreakerCountdown.TICK_INTERVAL)
            countdown.tick(BreakerCountdown.TICK_INTERVAL)
        }
    }
    UsageBreakerScreen(
        state = UsageBreakerUiState(
            appLabel = appLabel,
            remainingSeconds = countdown.remainingSeconds,
            progress = countdown.progress,
            canOpenAnyway = countdown.canOpenAnyway,
            breathPhase = countdown.breathPhase,
            breathScale = countdown.breathScale(reducedMotion),
        ),
        onEvent = onEvent,
        modifier = modifier,
    )
}
