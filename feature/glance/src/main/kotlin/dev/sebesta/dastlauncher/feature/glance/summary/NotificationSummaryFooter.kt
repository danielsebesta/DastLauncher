package dev.sebesta.dastlauncher.feature.glance.summary

import android.text.format.DateFormat
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.feature.glance.R
import java.util.Date
import dev.sebesta.dastlauncher.core.ui.R as UiR

@Composable
internal fun NotificationSummaryFooter(
    nextSummaryMillis: Long?,
    onEvent: (NotificationSummaryEvent) -> Unit,
    modifier: Modifier = Modifier,
    quietOnly: Boolean = false,
    hasQuietNotifications: Boolean = false,
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Spacing.Small)) {
        if (hasQuietNotifications) {
            OutlinedButton(
                onClick = { onEvent(NotificationSummaryEvent.QuietClear.Requested) },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(text = stringResource(UiR.string.ui_rules_clear_quiet))
            }
        }
        if (!quietOnly) {
            Text(
                text = if (nextSummaryMillis == null) {
                    stringResource(R.string.glance_summary_schedule_hint)
                } else {
                    stringResource(
                        R.string.glance_summary_next_at,
                        DateFormat.getTimeFormat(LocalContext.current).format(Date(nextSummaryMillis)),
                    )
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (nextSummaryMillis == null) {
                FilledTonalButton(
                    onClick = { onEvent(NotificationSummaryEvent.ScheduleRequested) },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(text = stringResource(R.string.glance_schedule_turn_on))
                }
            }
        }
        TextButton(onClick = { onEvent(NotificationSummaryEvent.Dismissed) }, modifier = Modifier.fillMaxWidth()) {
            Text(text = stringResource(R.string.glance_summary_close))
        }
    }
}

@Preview(widthDp = 360)
@Composable
private fun NotificationSummaryFooterPreview() {
    DastLauncherTheme { NotificationSummaryFooter(nextSummaryMillis = null, onEvent = {}) }
}

@Preview(widthDp = 360)
@Composable
private fun NotificationSummaryFooterScheduledPreview() {
    DastLauncherTheme {
        NotificationSummaryFooter(nextSummaryMillis = NotificationSummaryPreviewData.NOW_MILLIS, onEvent = {})
    }
}

@Preview(widthDp = 360)
@Composable
private fun NotificationSummaryFooterQuietPreview() {
    DastLauncherTheme {
        NotificationSummaryFooter(
            nextSummaryMillis = null,
            onEvent = {},
            quietOnly = true,
            hasQuietNotifications = true,
        )
    }
}
