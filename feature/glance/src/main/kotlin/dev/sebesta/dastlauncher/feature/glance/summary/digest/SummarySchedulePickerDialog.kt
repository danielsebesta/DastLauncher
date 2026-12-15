package dev.sebesta.dastlauncher.feature.glance.summary.digest

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.data.settings.SummarySchedule
import dev.sebesta.dastlauncher.feature.glance.R

/**
 * "Close & schedule next" with no schedule set up: says in one paragraph what the scheduled summary is, lets the user
 * adjust its times, and turns it on once the notification permission is in hand. A refused permission keeps it off
 * and says so.
 */
@Composable
internal fun SummarySchedulePickerDialog(
    initial: SummarySchedule,
    permissionDenied: Boolean,
    onTurnOn: (SummarySchedule) -> Unit,
    onDeny: () -> Unit,
    onDismiss: () -> Unit,
) {
    var schedule by remember { mutableStateOf(initial) }
    val permission = rememberSummaryNotificationPermission { result ->
        if (result) onTurnOn(schedule) else onDeny()
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = stringResource(R.string.glance_schedule_title)) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(Spacing.Medium),
            ) {
                Text(
                    text = stringResource(R.string.glance_schedule_explanation),
                    style = MaterialTheme.typography.bodyMedium,
                )
                SummaryTimesGroup(schedule = schedule, onChange = { schedule = it })
                if (permissionDenied) {
                    Text(
                        text = stringResource(R.string.glance_schedule_permission_denied),
                        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = permission::request) {
                Text(text = stringResource(R.string.glance_schedule_turn_on))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(text = stringResource(R.string.glance_schedule_cancel)) }
        },
    )
}

@Preview
@Composable
private fun SummarySchedulePickerDialogPreview() {
    DastLauncherTheme {
        SummarySchedulePickerDialog(
            initial = SummarySchedule(enabled = true),
            permissionDenied = false,
            onTurnOn = {},
            onDeny = {},
            onDismiss = {},
        )
    }
}

@Preview
@Composable
private fun SummarySchedulePickerDialogDeniedPreview() {
    DastLauncherTheme {
        SummarySchedulePickerDialog(
            initial = SummarySchedule(enabled = true),
            permissionDenied = true,
            onTurnOn = {},
            onDeny = {},
            onDismiss = {},
        )
    }
}
