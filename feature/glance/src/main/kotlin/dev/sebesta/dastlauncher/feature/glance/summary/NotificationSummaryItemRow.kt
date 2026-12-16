package dev.sebesta.dastlauncher.feature.glance.summary

import android.text.format.DateUtils
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.feature.glance.R

/** From this font scale on, the age moves to its own line so the title keeps room. */
private const val STACKED_FONT_SCALE = 1.5f
private const val PREVIEW_MINUTES_AGO = 5L

/**
 * One notification of an app: its lock-screen title with its age, and one line of its lock-screen text; a
 * notification a lock screen would hide says only that its contents are hidden. A tap opens it. The end button,
 * also offered as an accessibility action, dismisses just this one while the system lets it go.
 */
@Composable
internal fun NotificationSummaryItemRow(
    appLabel: String,
    notification: SummaryNotification,
    nowMillis: Long,
    onEvent: (NotificationSummaryEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val dismissLabel = stringResource(R.string.glance_summary_dismiss_notification, appLabel)
    val dismiss = { onEvent(NotificationSummaryEvent.NotificationDismissed(notification.key)) }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = Sizes.MinTouchTarget)
            .padding(start = Spacing.Large + Sizes.AppIcon + Spacing.Medium),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .clickable(onClickLabel = stringResource(R.string.glance_summary_open), role = Role.Button) {
                    onEvent(NotificationSummaryEvent.NotificationTapped(notification.key))
                }
                .semantics {
                    if (notification.clearable) {
                        customActions = listOf(
                            CustomAccessibilityAction(dismissLabel) {
                                dismiss()
                                true
                            },
                        )
                    }
                }
                .heightIn(min = Sizes.MinTouchTarget)
                .padding(vertical = Spacing.Small),
        ) {
            val lead = notification.title
                ?: stringResource(R.string.glance_summary_contents_hidden).takeIf { notification.contentsHidden }
            TitleAndAge(lead = lead, age = relativeTime(LocalContext.current, notification.postedAtMillis, nowMillis))
            notification.text?.let { text ->
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (notification.clearable) {
            IconButton(onClick = dismiss) {
                Icon(imageVector = Icons.Outlined.Close, contentDescription = dismissLabel)
            }
        } else {
            // Keeps the text in the same column as on the rows that have the button.
            Spacer(modifier = Modifier.size(Sizes.MinTouchTarget))
        }
    }
}

@Composable
private fun TitleAndAge(lead: String?, age: String) {
    val style = MaterialTheme.typography.titleSmall
    val color = MaterialTheme.colorScheme.onSurface
    when {
        lead == null -> Text(text = age, style = style, color = color, maxLines = 1)

        LocalDensity.current.fontScale >= STACKED_FONT_SCALE -> Column {
            Text(text = lead, style = style, color = color, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(text = age, style = style, color = color, maxLines = 1)
        }

        else -> Row {
            // The age is not weighted, so it is measured first and only the title gives way.
            Text(
                text = lead,
                modifier = Modifier.weight(1f, fill = false),
                style = style,
                color = color,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = stringResource(R.string.glance_summary_age_suffix, age),
                style = style,
                color = color,
                maxLines = 1,
                softWrap = false,
            )
        }
    }
}

@Preview
@Composable
private fun NotificationSummaryItemRowPreview() {
    DastLauncherTheme {
        NotificationSummaryItemRow(
            appLabel = "Chat",
            notification = SummaryNotification("k", "Alice", "Are we still on for lunch?", 0, clearable = true),
            nowMillis = PREVIEW_MINUTES_AGO * DateUtils.MINUTE_IN_MILLIS,
            onEvent = {},
        )
    }
}

@Preview
@Composable
private fun NotificationSummaryItemRowHiddenPreview() {
    DastLauncherTheme {
        NotificationSummaryItemRow(
            appLabel = "Bank",
            notification = SummaryNotification("k", null, null, 0, clearable = false),
            nowMillis = DateUtils.HOUR_IN_MILLIS,
            onEvent = {},
        )
    }
}
