package dev.sebesta.dastlauncher.core.designsystem.component

import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme

// DatePicker, DatePickerDialog and rememberDatePickerState are stable in Material 3 1.5.0, so this file needs
// no experimental opt-in. The wrapper exists for the house rules below, not to hide an annotation.

/**
 * Picking one day in a dialog: a reminder date, a "hide until" date. The caller shows the dialog by composing
 * it and takes it away in [onDismissRequest] or [onConfirm]; there is no inline form, because a calendar grid
 * inside a settings list would swallow the list's own scrolling.
 *
 * [initialSelectedDateMillis] is UTC midnight of the chosen day, as Material counts it, or null for no
 * preselection; [onConfirm] hands back the same form, and the confirm button stays disabled until a day is
 * actually selected so it can never confirm nothing. Restrict the choice with [yearRange] and
 * [selectableDates] rather than validating after the fact.
 *
 * The mode toggle stays on: typing the date is the way in for TalkBack, switch access and a 200 % font scale,
 * where the grid is cramped, and Material's own headline, month names and day descriptions are already
 * localised and mirrored in RTL. Month paging and the mode switch ride the theme's motion scheme, a snap under
 * reduced motion. [confirmLabel] and [dismissLabel] are the caller's words ("Set date", "Cancel"), localised
 * with the rest of the page.
 */
@Composable
fun DastDatePickerDialog(
    initialSelectedDateMillis: Long?,
    onDismissRequest: () -> Unit,
    onConfirm: (selectedDateMillis: Long) -> Unit,
    confirmLabel: String,
    dismissLabel: String,
    modifier: Modifier = Modifier,
    yearRange: IntRange = DatePickerDefaults.YearRange,
    selectableDates: SelectableDates = DatePickerDefaults.AllDates,
) {
    val state = rememberDatePickerState(
        initialSelectedDateMillis = initialSelectedDateMillis,
        yearRange = yearRange,
        selectableDates = selectableDates,
    )
    DatePickerDialog(
        onDismissRequest = onDismissRequest,
        confirmButton = {
            TextButton(
                onClick = { state.selectedDateMillis?.let(onConfirm) },
                enabled = state.selectedDateMillis != null,
            ) {
                Text(text = confirmLabel)
            }
        },
        modifier = modifier,
        dismissButton = {
            TextButton(onClick = onDismissRequest) {
                Text(text = dismissLabel)
            }
        },
    ) {
        DatePicker(state = state, showModeToggle = true)
    }
}

@Preview(widthDp = 360)
@Composable
private fun DastDatePickerDialogPreview() {
    DastLauncherTheme {
        DastDatePickerDialog(
            initialSelectedDateMillis = null,
            onDismissRequest = {},
            onConfirm = {},
            confirmLabel = "Set date",
            dismissLabel = "Cancel",
        )
    }
}
