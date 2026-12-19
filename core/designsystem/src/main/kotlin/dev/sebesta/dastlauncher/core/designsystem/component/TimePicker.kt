package dev.sebesta.dastlauncher.core.designsystem.component

import android.text.format.DateFormat
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimeInput
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDialog
import androidx.compose.material3.TimePickerDialogDefaults
import androidx.compose.material3.TimePickerDisplayMode
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme

@Composable
fun DastTimePickerDialog(
    initialHour: Int,
    initialMinute: Int,
    onDismissRequest: () -> Unit,
    onConfirm: (hour: Int, minute: Int) -> Unit,
    confirmLabel: String,
    dismissLabel: String,
    modifier: Modifier = Modifier,
    is24Hour: Boolean? = null,
    title: String? = null,
) {
    val context = LocalContext.current
    val state = rememberTimePickerState(
        initialHour = initialHour.coerceIn(0, MAX_HOUR),
        initialMinute = initialMinute.coerceIn(0, MAX_MINUTE),
        is24Hour = is24Hour ?: DateFormat.is24HourFormat(context),
    )
    var displayMode by remember { mutableStateOf(TimePickerDisplayMode.Picker) }
    TimePickerDialog(
        onDismissRequest = onDismissRequest,
        confirmButton = {
            TextButton(onClick = { onConfirm(state.hour, state.minute) }) {
                Text(text = confirmLabel)
            }
        },
        title = {
            if (title != null) {
                Text(text = title)
            } else {
                TimePickerDialogDefaults.Title(displayMode = displayMode)
            }
        },
        modifier = modifier,
        modeToggleButton = {
            TimePickerDialogDefaults.DisplayModeToggle(
                onDisplayModeChange = {
                    displayMode = if (displayMode == TimePickerDisplayMode.Picker) {
                        TimePickerDisplayMode.Input
                    } else {
                        TimePickerDisplayMode.Picker
                    }
                },
                displayMode = displayMode,
            )
        },
        dismissButton = {
            TextButton(onClick = onDismissRequest) {
                Text(text = dismissLabel)
            }
        },
    ) {
        if (displayMode == TimePickerDisplayMode.Input) {
            TimeInput(state = state)
        } else {
            TimePicker(state = state)
        }
    }
}

private const val MAX_HOUR = 23
private const val MAX_MINUTE = 59

@Preview(widthDp = 360)
@Composable
private fun DastTimePickerDialogPreview() {
    DastLauncherTheme {
        DastTimePickerDialog(
            initialHour = 7,
            initialMinute = 30,
            onDismissRequest = {},
            onConfirm = { _, _ -> },
            confirmLabel = "Set time",
            dismissLabel = "Cancel",
            is24Hour = true,
        )
    }
}
