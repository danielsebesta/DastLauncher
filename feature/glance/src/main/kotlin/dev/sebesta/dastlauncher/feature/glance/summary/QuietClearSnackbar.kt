package dev.sebesta.dastlauncher.feature.glance.summary

import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.DastSnackbarHost
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.ui.R as UiR

@Composable
internal fun QuietClearSnackbar(
    pendingId: Long?,
    onEvent: (NotificationSummaryEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val host = remember { SnackbarHostState() }
    val message = stringResource(UiR.string.ui_rules_cleared)
    val undoLabel = stringResource(UiR.string.ui_rules_undo)
    val currentOnEvent by rememberUpdatedState(onEvent)
    LaunchedEffect(pendingId) {
        if (pendingId != null) {
            val result = host.showSnackbar(
                message = message,
                actionLabel = undoLabel,
                duration = SnackbarDuration.Long,
            )
            currentOnEvent(
                when (result) {
                    SnackbarResult.ActionPerformed -> NotificationSummaryEvent.QuietClear.Undone(pendingId)
                    SnackbarResult.Dismissed -> NotificationSummaryEvent.QuietClear.Expired(pendingId)
                },
            )
        }
    }
    DastSnackbarHost(hostState = host, modifier = modifier)
}

@Preview(widthDp = 360)
@Composable
private fun QuietClearSnackbarPreview() {
    DastLauncherTheme { QuietClearSnackbar(pendingId = 1L, onEvent = {}) }
}
