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
import androidx.compose.ui.draw.clip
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
import dev.sebesta.dastlauncher.core.model.MessageAttachment
import dev.sebesta.dastlauncher.core.ui.notifications.previewLine
import dev.sebesta.dastlauncher.data.notifications.model.SheetSummary
import dev.sebesta.dastlauncher.feature.glance.R

private const val STACKED_FONT_SCALE = 1.5f
private const val PREVIEW_MINUTES_AGO = 5L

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
                .clip(MaterialTheme.shapes.medium)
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
            val contents = notification.contents
            val line = previewLine(contents.text, contents.own, contents.sender, contents.attachment)
            TitleAndAge(
                lead = contents.title,
                age = relativeTime(LocalContext.current, notification.postedAtMillis, nowMillis),
            )
            if (line.isNotEmpty()) {
                Text(
                    text = line,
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
            Spacer(modifier = Modifier.size(Sizes.MinTouchTarget))
        }
    }
}

@Composable
private fun TitleAndAge(lead: String, age: String) {
    val style = MaterialTheme.typography.titleSmall
    val color = MaterialTheme.colorScheme.onSurface
    when {
        lead.isEmpty() -> Text(text = age, style = style, color = color, maxLines = 1)

        LocalDensity.current.fontScale >= STACKED_FONT_SCALE -> Column {
            Text(text = lead, style = style, color = color, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(text = age, style = style, color = color, maxLines = 1)
        }

        else -> Row {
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
            notification = SummaryNotification(
                key = "k",
                contents = SheetSummary("Alice", "Are we still on for lunch?"),
                postedAtMillis = 0,
                clearable = true,
            ),
            nowMillis = PREVIEW_MINUTES_AGO * DateUtils.MINUTE_IN_MILLIS,
            onEvent = {},
        )
    }
}

@Preview
@Composable
private fun NotificationSummaryItemRowPhotoPreview() {
    DastLauncherTheme {
        NotificationSummaryItemRow(
            appLabel = "Chat",
            notification = SummaryNotification(
                key = "k",
                contents = SheetSummary("Hike", sender = "Bob", attachment = MessageAttachment.Image),
                postedAtMillis = 0,
                clearable = false,
            ),
            nowMillis = DateUtils.HOUR_IN_MILLIS,
            onEvent = {},
        )
    }
}
