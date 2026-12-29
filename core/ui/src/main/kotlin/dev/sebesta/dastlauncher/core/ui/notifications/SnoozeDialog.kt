package dev.sebesta.dastlauncher.core.ui.notifications

import android.text.format.DateFormat
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsNavigationRow
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.model.NoticeSnooze
import dev.sebesta.dastlauncher.core.ui.R
import java.time.ZonedDateTime
import java.util.Date

@Composable
internal fun SnoozeDialog(onSelect: (NoticeSnooze) -> Unit, onBack: () -> Unit) {
    val now = ZonedDateTime.now()
    val evening = now.plus(NoticeSnooze.Evening.delay(now))
    val time = DateFormat.getTimeFormat(LocalContext.current).format(Date.from(evening.toInstant()))
    AlertDialog(
        onDismissRequest = onBack,
        title = { Text(stringResource(R.string.ui_snooze)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                SettingsNavigationRow(
                    title = stringResource(R.string.ui_snooze_short),
                    onClick = { onSelect(NoticeSnooze.QuarterHour) },
                )
                SettingsNavigationRow(
                    title = stringResource(R.string.ui_snooze_hour),
                    onClick = { onSelect(NoticeSnooze.Hour) },
                )
                SettingsNavigationRow(
                    title = stringResource(
                        if (evening.toLocalDate() == now.toLocalDate()) {
                            R.string.ui_snooze_today
                        } else {
                            R.string.ui_snooze_tomorrow
                        },
                        time,
                    ),
                    onClick = { onSelect(NoticeSnooze.Evening) },
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onBack) { Text(stringResource(android.R.string.cancel)) }
        },
    )
}

@Preview
@Composable
private fun SnoozeDialogPreview() {
    DastLauncherTheme { SnoozeDialog({}, {}) }
}
