package dev.sebesta.dastlauncher.feature.usagebreaker

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Modifier
import dev.sebesta.dastlauncher.core.designsystem.systembars.RequestSystemBarBackdrop
import dev.sebesta.dastlauncher.core.designsystem.systembars.SystemBarBackdrop
import dev.sebesta.dastlauncher.core.designsystem.systembars.SystemBarLayer
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.feature.usagebreaker.logic.BreakerCountdown
import kotlinx.coroutines.delay
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun UsageBreakerPause(
    appLabel: String,
    onEvent: (UsageBreakerEvent) -> Unit,
    modifier: Modifier = Modifier,
    pauseLength: Duration = BreakerCountdown.DEFAULT_DURATION,
    reason: PauseReason = PauseReason.OpenApp,
) {
    val reducedMotion = DastTheme.reducedMotion
    val countdown = remember(appLabel, pauseLength, reason) { BreakerCountdown(duration = pauseLength) }
    LaunchedEffect(countdown, reducedMotion) {
        if (reducedMotion) countdown.runInSteps() else countdown.runWithEveryFrame()
    }
    val state by remember(countdown, appLabel, reason) {
        derivedStateOf {
            UsageBreakerUiState(
                appLabel = appLabel,
                remainingSeconds = countdown.remainingSeconds,
                progressInSeconds = countdown.progressInSeconds,
                canOpenAnyway = countdown.canOpenAnyway,
                breathPhase = countdown.breathPhase,
                reason = reason,
            )
        }
    }
    val page = SystemBarBackdrop.overSurface(MaterialTheme.colorScheme.background)
    RequestSystemBarBackdrop(page, SystemBarLayer.Overlay)
    UsageBreakerScreen(
        state = state,
        progress = { countdown.progress },
        breathScale = { countdown.breathScale(reducedMotion) },
        onEvent = onEvent,
        modifier = modifier,
    )
}

private suspend fun BreakerCountdown.runWithEveryFrame() {
    var last = withFrameMillis { it }
    while (!isFinished) {
        withFrameMillis { now ->
            tick((now - last).milliseconds)
            last = now
        }
    }
}

private suspend fun BreakerCountdown.runInSteps() {
    while (!isFinished) {
        delay(BreakerCountdown.STILL_STEP)
        tick(BreakerCountdown.STILL_STEP)
    }
}
