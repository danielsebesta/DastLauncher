package dev.sebesta.dastlauncher.feature.apppopup.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.feature.apppopup.AppPopupEvent
import dev.sebesta.dastlauncher.feature.apppopup.R
import dev.sebesta.dastlauncher.feature.apppopup.RowNotification
import dev.sebesta.dastlauncher.feature.apppopup.logic.PopupMetrics

/** The app's cards: normal ones first, silent ones under their own heading, five until "Show all". */
@Composable
internal fun RowNotificationsBlock(
    notifications: List<RowNotification>,
    nowMillis: Long,
    onEvent: (AppPopupEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    val ordered = notifications.filterNot { it.silent } + notifications.filter { it.silent }
    val shown = if (expanded) ordered else ordered.take(PopupMetrics.MAX_NOTIFICATION_CARDS)
    val clearable = ordered.filter { it.clearable }.map { it.key }
    Column(modifier.fillMaxWidth()) {
        BlockHeading(text = stringResource(R.string.apppopup_heading_notifications))
        shown.forEachIndexed { index, notification ->
            if (notification.silent && shown.getOrNull(index - 1)?.silent != true) SilentHeading()
            RowNotificationCard(notification = notification, nowMillis = nowMillis, onEvent = onEvent)
        }
        Row(
            Modifier.fillMaxWidth().padding(horizontal = Spacing.Small),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            if (ordered.size > PopupMetrics.MAX_NOTIFICATION_CARDS) {
                TextButton(onClick = { expanded = !expanded }) {
                    Text(
                        text = if (expanded) {
                            stringResource(R.string.apppopup_show_fewer)
                        } else {
                            stringResource(R.string.apppopup_show_all, ordered.size)
                        },
                    )
                }
            }
            if (clearable.size >= 2) {
                TextButton(onClick = { onEvent(AppPopupEvent.ClearNotifications(clearable)) }) {
                    Text(text = stringResource(R.string.apppopup_clear_all))
                }
            }
        }
    }
}

@Composable
private fun SilentHeading() {
    Text(
        text = stringResource(R.string.apppopup_heading_silent),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.Large, vertical = Spacing.Small)
            .semantics { heading() },
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Preview
@Composable
private fun RowNotificationsBlockPreview() {
    DastLauncherTheme {
        RowNotificationsBlock(
            notifications = listOf(
                RowNotification("a", "Alice", "On my way", postedAtMillis = 0),
                RowNotification("b", "Bob", "Lunch?", postedAtMillis = 0, silent = true),
            ),
            nowMillis = 0,
            onEvent = {},
        )
    }
}
