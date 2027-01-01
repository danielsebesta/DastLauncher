package dev.sebesta.dastlauncher.feature.settings.modes

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.feature.usagebreaker.PauseReason
import dev.sebesta.dastlauncher.feature.usagebreaker.UsageBreakerEvent
import dev.sebesta.dastlauncher.feature.usagebreaker.UsageBreakerPause
import kotlin.time.Duration.Companion.seconds

@Composable
internal fun LeavingModePause(leaving: LeavingMode, onLeave: () -> Unit, onStay: () -> Unit) {
    val currentOnStay by rememberUpdatedState(onStay)
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { currentOnStay() }
    Dialog(
        onDismissRequest = onStay,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
    ) {
        UsageBreakerPause(
            appLabel = leaving.name,
            pauseLength = leaving.pauseLength,
            reason = PauseReason.LeaveMode,
            onEvent = { event ->
                when (event) {
                    UsageBreakerEvent.OpenAnyway -> onLeave()
                    UsageBreakerEvent.NotNow -> onStay()
                }
            },
        )
    }
}

@Preview
@Composable
private fun LeavingModePausePreview() {
    DastLauncherTheme {
        LeavingModePause(leaving = LeavingMode("Detox", 5.seconds), onLeave = {}, onStay = {})
    }
}
