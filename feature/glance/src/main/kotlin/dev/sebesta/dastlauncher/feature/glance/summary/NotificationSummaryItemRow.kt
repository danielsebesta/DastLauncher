package dev.sebesta.dastlauncher.feature.glance.summary

import android.text.format.DateUtils
import androidx.compose.foundation.combinedClickable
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
import dev.sebesta.dastlauncher.core.ui.notifications.NoticeRuleButton
import dev.sebesta.dastlauncher.core.ui.notifications.NotificationAvatar
import dev.sebesta.dastlauncher.core.ui.notifications.previewLine
import dev.sebesta.dastlauncher.core.ui.notifications.rememberNoticeMenu
import dev.sebesta.dastlauncher.data.notifications.model.SheetSummary
import dev.sebesta.dastlauncher.feature.glance.R
import dev.sebesta.dastlauncher.core.ui.R as UiR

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
    val menu = rememberCardMenu(notification, onEvent)
    val dismissLabel = stringResource(R.string.glance_summary_dismiss_notification, appLabel)
    val dismiss = { onEvent(NotificationSummaryEvent.NotificationDismissed(notification.key)) }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = Sizes.MinTouchTarget)
            .padding(start = Spacing.Large, end = Spacing.ExtraSmall),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SummaryAvatar(notification)
        Column(
            modifier = Modifier
                .weight(1f)
                .clip(MaterialTheme.shapes.medium)
                .combinedClickable(
                    onClickLabel = stringResource(R.string.glance_summary_open),
                    role = Role.Button,
                    onLongClick = menu,
                    onLongClickLabel = stringResource(UiR.string.ui_rules_title),
                ) {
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
            SummaryText(notification, nowMillis)
        }
        if (menu != null) NoticeRuleButton(menu)
        if (notification.clearable) {
            IconButton(onClick = dismiss) {
                Icon(
                    imageVector = Icons.Outlined.Close,
                    contentDescription = dismissLabel,
                    modifier = Modifier.size(Sizes.SmallIcon),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            Spacer(modifier = Modifier.size(Sizes.MinTouchTarget))
        }
    }
}

@Composable
private fun SummaryAvatar(notification: SummaryNotification) {
    if (notification.avatar != null && LocalDensity.current.fontScale < STACKED_FONT_SCALE) {
        NotificationAvatar(
            picture = notification.avatar,
            name = notification.contents.title,
            modifier = Modifier.padding(end = Spacing.Medium),
            size = Sizes.AppIconSmall,
        )
    }
}

@Composable
private fun SummaryText(notification: SummaryNotification, nowMillis: Long) {
    Column {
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
}

@Composable
private fun TitleAndAge(lead: String, age: String) {
    val ageStyle = MaterialTheme.typography.labelMedium
    val ageColor = MaterialTheme.colorScheme.onSurfaceVariant
    val style = MaterialTheme.typography.titleSmall
    val color = MaterialTheme.colorScheme.onSurface
    when {
        lead.isEmpty() -> Text(text = age, style = ageStyle, color = ageColor, maxLines = 1)

        LocalDensity.current.fontScale >= STACKED_FONT_SCALE -> Column {
            Text(text = lead, style = style, color = color, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(text = age, style = ageStyle, color = ageColor, maxLines = 1)
        }

        else -> Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = lead,
                modifier = Modifier.weight(1f).padding(end = Spacing.Small),
                style = style,
                color = color,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = age,
                style = ageStyle,
                color = ageColor,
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

@Composable
private fun rememberCardMenu(
    notification: SummaryNotification,
    onEvent: (NotificationSummaryEvent) -> Unit,
): (() -> Unit)? = rememberNoticeMenu(
    notification.options,
    onSnooze = if (notification.clearable && !notification.collected) {
        { onEvent(NotificationSummaryEvent.Snooze(notification.key, it)) }
    } else {
        null
    },
    onChange = { onEvent(NotificationSummaryEvent.RuleChanged(it)) },
)
