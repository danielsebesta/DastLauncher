package dev.sebesta.dastlauncher.feature.usagebreaker

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import dev.sebesta.dastlauncher.core.designsystem.motion.rememberReducedMotion
import dev.sebesta.dastlauncher.core.designsystem.systembars.RequestSystemBarBackdrop
import dev.sebesta.dastlauncher.core.designsystem.systembars.SystemBarBackdrop
import dev.sebesta.dastlauncher.core.designsystem.systembars.SystemBarLayer
import dev.sebesta.dastlauncher.feature.usagebreaker.logic.BreakerCountdown
import kotlinx.coroutines.delay
import kotlin.time.Duration

@Composable
fun UsageBreakerPause(
    appLabel: String,
    onEvent: (UsageBreakerEvent) -> Unit,
    modifier: Modifier = Modifier,
    pauseLength: Duration = BreakerCountdown.DEFAULT_DURATION,
    reason: PauseReason = PauseReason.OpenApp,
) {
    val reducedMotion = rememberReducedMotion()
    val countdown = remember(appLabel, pauseLength, reason) { BreakerCountdown(duration = pauseLength) }
    LaunchedEffect(countdown) {
        while (!countdown.isFinished) {
            delay(BreakerCountdown.TICK_INTERVAL)
            countdown.tick(BreakerCountdown.TICK_INTERVAL)
        }
    }
    val page = SystemBarBackdrop.overSurface(MaterialTheme.colorScheme.background)
    RequestSystemBarBackdrop(page, SystemBarLayer.Overlay)
    UsageBreakerScreen(
        state = UsageBreakerUiState(
            appLabel = appLabel,
            remainingSeconds = countdown.remainingSeconds,
            progress = countdown.progress,
            canOpenAnyway = countdown.canOpenAnyway,
            breathPhase = countdown.breathPhase,
            breathScale = countdown.breathScale(reducedMotion),
            reason = reason,
        ),
        onEvent = onEvent,
        modifier = modifier,
    )
}
