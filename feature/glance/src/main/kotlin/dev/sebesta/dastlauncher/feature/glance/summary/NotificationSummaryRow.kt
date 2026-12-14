package dev.sebesta.dastlauncher.feature.glance.summary

import android.text.format.DateUtils
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.AppRow
import dev.sebesta.dastlauncher.core.designsystem.component.Backdrop
import dev.sebesta.dastlauncher.core.designsystem.component.ProfileBadge
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.data.icons.AppIcon
import dev.sebesta.dastlauncher.feature.glance.R
import dev.sebesta.dastlauncher.core.designsystem.R as DesignSystemR

/** Badge counts stop here, as on the app rows, and the badge reads 99+. */
private const val MAX_SHOWN_COUNT = 99

/** From this font scale on, the age moves to its own line so the title keeps room. */
private const val STACKED_FONT_SCALE = 1.5f
private const val PREVIEW_MINUTES_AGO = 5L
private const val PREVIEW_WORK_SERIAL = 10L

/**
 * One app in the summary: icon, name, count, and the newest notification's lock-screen title with its age. A tap
 * opens that notification; the end button, also offered as an accessibility action, dismisses the app's notifications
 * when the system lets them go.
 */
@Composable
internal fun NotificationSummaryRow(
    group: NotificationSummaryGroup,
    nowMillis: Long,
    onEvent: (NotificationSummaryEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val dismissLabel = stringResource(R.string.glance_summary_dismiss_app, group.label)
    val dismiss = { onEvent(NotificationSummaryEvent.GroupDismissed(group.appId)) }
    val canDismiss = group.clearableKeys.isNotEmpty()
    AppRow(
        label = group.label,
        onClick = { onEvent(NotificationSummaryEvent.GroupTapped(group.appId)) },
        onClickLabel = stringResource(R.string.glance_summary_open),
        icon = {
            AppIcon(
                id = group.appId,
                label = group.label,
                badge = if (group.workProfile) {
                    { ProfileBadge(painter = painterResource(DesignSystemR.drawable.designsystem_ic_work)) }
                } else {
                    null
                },
            )
        },
        modifier = modifier,
        preview = { SummaryLine(title = group.title, postedAtMillis = group.postedAtMillis, nowMillis = nowMillis) },
        notificationCount = group.count.coerceAtMost(MAX_SHOWN_COUNT),
        notificationCountExceedsCap = group.count > MAX_SHOWN_COUNT,
        profileLabel = if (group.workProfile) stringResource(R.string.glance_summary_work) else null,
        backdrop = Backdrop.Surface,
        trailing = {
            if (canDismiss) {
                IconButton(onClick = dismiss) {
                    Icon(imageVector = Icons.Outlined.Close, contentDescription = dismissLabel)
                }
            } else {
                // Keeps the count badge in the same column as on the rows that have the button.
                Spacer(modifier = Modifier.size(Sizes.MinTouchTarget))
            }
        },
        customActions = if (canDismiss) {
            listOf(
                CustomAccessibilityAction(dismissLabel) {
                    dismiss()
                    true
                },
            )
        } else {
            emptyList()
        },
    )
}

@Composable
private fun SummaryLine(title: String?, postedAtMillis: Long, nowMillis: Long) {
    val style = MaterialTheme.typography.bodyMedium
    val color = MaterialTheme.colorScheme.onSurfaceVariant
    val titleText = title ?: stringResource(R.string.glance_summary_contents_hidden)
    val age = relativeTime(postedAtMillis, nowMillis)
    if (LocalDensity.current.fontScale >= STACKED_FONT_SCALE) {
        Column {
            Text(text = titleText, style = style, color = color, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(text = age, style = style, color = color)
        }
    } else {
        // The age is not weighted, so it is measured first and only the title gives way.
        Row {
            Text(
                text = titleText,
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

private fun relativeTime(postedAtMillis: Long, nowMillis: Long): String = DateUtils.getRelativeTimeSpanString(
    postedAtMillis.coerceAtMost(nowMillis),
    nowMillis,
    DateUtils.MINUTE_IN_MILLIS,
    DateUtils.FORMAT_ABBREV_RELATIVE,
).toString()

@Preview
@Composable
private fun NotificationSummaryRowPreview() {
    DastLauncherTheme {
        NotificationSummaryRow(
            group = NotificationSummaryGroup(
                appId = AppEntryId("dev.example.chat", "Main", 0),
                label = "Chat",
                workProfile = false,
                count = 3,
                title = "Alice",
                postedAtMillis = 0,
                newestKey = "k",
                clearableKeys = listOf("k"),
            ),
            nowMillis = PREVIEW_MINUTES_AGO * DateUtils.MINUTE_IN_MILLIS,
            onEvent = {},
        )
    }
}

@Preview
@Composable
private fun NotificationSummaryRowHiddenPreview() {
    DastLauncherTheme {
        NotificationSummaryRow(
            group = NotificationSummaryGroup(
                appId = AppEntryId("dev.example.bank", "Main", PREVIEW_WORK_SERIAL),
                label = "Bank",
                workProfile = true,
                count = 1,
                title = null,
                postedAtMillis = 0,
                newestKey = "k",
                clearableKeys = emptyList(),
            ),
            nowMillis = DateUtils.HOUR_IN_MILLIS,
            onEvent = {},
        )
    }
}
