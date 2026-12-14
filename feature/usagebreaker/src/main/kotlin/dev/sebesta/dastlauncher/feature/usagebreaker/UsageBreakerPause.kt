package dev.sebesta.dastlauncher.feature.usagebreaker

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import dev.sebesta.dastlauncher.core.designsystem.motion.rememberReducedMotion
import dev.sebesta.dastlauncher.feature.usagebreaker.logic.BreakerCountdown
import kotlinx.coroutines.delay
import kotlin.time.Duration

/**
 * The stateful pause: owns the countdown clock for one pending launch and feeds [UsageBreakerScreen] from it.
 * A new [appLabel] or [pauseLength] starts a fresh countdown; leaving the composition stops the clock.
 * [pauseLength] defaults to [BreakerCountdown.DEFAULT_DURATION]; the host passes the configured length from
 * `data/usagebreaker`.
 */
@Composable
fun UsageBreakerPause(
    appLabel: String,
    onEvent: (UsageBreakerEvent) -> Unit,
    modifier: Modifier = Modifier,
    pauseLength: Duration = BreakerCountdown.DEFAULT_DURATION,
) {
    val reducedMotion = rememberReducedMotion()
    val countdown = remember(appLabel, pauseLength) { BreakerCountdown(duration = pauseLength) }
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
