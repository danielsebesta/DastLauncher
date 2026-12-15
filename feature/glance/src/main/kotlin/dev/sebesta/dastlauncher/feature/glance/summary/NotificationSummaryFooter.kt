package dev.sebesta.dastlauncher.feature.glance.summary

import android.text.format.DateFormat
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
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

/**
 * "Close & schedule next" and "Close summary", with one line under them: when the next scheduled summary comes, or
 * what the schedule would do while none is set up.
 */
@Composable
internal fun NotificationSummaryFooter(
    nextSummaryMillis: Long?,
    onEvent: (NotificationSummaryEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Spacing.Small)) {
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
        Button(
            onClick = { onEvent(NotificationSummaryEvent.CloseAndScheduleNext) },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(text = stringResource(R.string.glance_summary_close_and_schedule))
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
