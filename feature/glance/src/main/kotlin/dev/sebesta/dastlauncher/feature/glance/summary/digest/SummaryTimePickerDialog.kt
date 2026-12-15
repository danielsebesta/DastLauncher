package dev.sebesta.dastlauncher.feature.glance.summary.digest

import android.text.format.DateFormat
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDialog
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.data.settings.SummaryTime
import dev.sebesta.dastlauncher.feature.glance.R

/** One time of day for the scheduled summary, picked on the clock in the device's 12- or 24-hour style. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SummaryTimePickerDialog(
    initial: SummaryTime,
    onConfirm: (SummaryTime) -> Unit,
    onDismiss: () -> Unit,
) {
    val state = rememberTimePickerState(
        initialHour = initial.hour,
        initialMinute = initial.minute,
        is24Hour = DateFormat.is24HourFormat(LocalContext.current),
    )
    TimePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = { onConfirm(SummaryTime(state.hour, state.minute)) }) {
                Text(text = stringResource(R.string.glance_schedule_time_confirm))
            }
        },
        title = { Text(text = stringResource(R.string.glance_schedule_time_title)) },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(text = stringResource(R.string.glance_schedule_cancel)) }
        },
    ) {
        TimePicker(state = state)
    }
}

@Preview
@Composable
private fun SummaryTimePickerDialogPreview() {
    DastLauncherTheme {
        SummaryTimePickerDialog(initial = PREVIEW_TIME, onConfirm = {}, onDismiss = {})
    }
}

private val PREVIEW_TIME = SummaryTime(8, 0)
