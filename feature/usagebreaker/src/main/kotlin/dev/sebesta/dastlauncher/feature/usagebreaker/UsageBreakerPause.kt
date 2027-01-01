package dev.sebesta.dastlauncher.feature.usagebreaker

import androidx.compose.animation.core.withInfiniteAnimationFrameNanos
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import dev.sebesta.dastlauncher.core.designsystem.haptics.DastHaptic
import dev.sebesta.dastlauncher.core.designsystem.haptics.rememberDastHaptics
import dev.sebesta.dastlauncher.core.designsystem.motion.rememberReducedMotion
import dev.sebesta.dastlauncher.core.designsystem.systembars.RequestSystemBarBackdrop
import dev.sebesta.dastlauncher.core.designsystem.systembars.SystemBarBackdrop
import dev.sebesta.dastlauncher.core.designsystem.systembars.SystemBarLayer
import dev.sebesta.dastlauncher.feature.usagebreaker.logic.BreakerCountdown
import dev.sebesta.dastlauncher.feature.usagebreaker.logic.TapStrength
import kotlin.time.Duration
import kotlin.time.Duration.Companion.nanoseconds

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
    val motion = remember(countdown, reducedMotion) { CountdownMotion(countdown, reducedMotion) }
    val haptics by rememberUpdatedState(rememberDastHaptics())
    LaunchedEffect(countdown) { countdown.run { haptics.perform(it) } }
    val page = SystemBarBackdrop.overSurface(MaterialTheme.colorScheme.background)
    RequestSystemBarBackdrop(page, SystemBarLayer.Overlay)
    val state by remember(countdown, appLabel, reason) {
        derivedStateOf {
            UsageBreakerUiState(
                appLabel = appLabel,
                remainingSeconds = countdown.remainingSeconds,
                isFinished = countdown.isFinished,
                breathPhase = countdown.breathing.phaseAt(countdown.elapsed),
                reason = reason,
            )
        }
    }
    UsageBreakerScreen(state = state, onEvent = onEvent, modifier = modifier, motion = motion)
}

private suspend fun BreakerCountdown.run(perform: (DastHaptic) -> Unit) {
    val taps = ArrayDeque(breathing.taps())
    var last = withInfiniteAnimationFrameNanos { it }
    while (!isFinished) {
        val now = withInfiniteAnimationFrameNanos { it }
        tick((now - last).coerceAtLeast(0L).nanoseconds)
        last = now
        var due: TapStrength? = null
        while (taps.isNotEmpty() && taps.first().at <= elapsed) due = taps.removeFirst().strength
        due?.let { perform(it.haptic()) }
    }
    perform(DastHaptic.Success)
}

private fun TapStrength.haptic(): DastHaptic = when (this) {
    TapStrength.Soft -> DastHaptic.Breath
    TapStrength.Firm -> DastHaptic.Snap
    TapStrength.Full -> DastHaptic.GestureThreshold
}
