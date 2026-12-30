package dev.sebesta.dastlauncher.feature.glance.summary

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.NotificationCountBadge
import dev.sebesta.dastlauncher.core.designsystem.component.ProfileBadge
import dev.sebesta.dastlauncher.core.designsystem.component.SegmentedCardGroup
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsNavigationRow
import dev.sebesta.dastlauncher.core.designsystem.component.items
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.data.icons.AppIcon
import dev.sebesta.dastlauncher.data.notifications.inbox.MAX_VISIBLE_BADGE_COUNT
import dev.sebesta.dastlauncher.feature.glance.R
import dev.sebesta.dastlauncher.core.designsystem.R as DesignSystemR

@Composable
internal fun NotificationSummaryGroupSection(
    group: NotificationSummaryGroup,
    expanded: Boolean,
    nowMillis: Long,
    onEvent: (NotificationSummaryEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val collapsedCount = NotificationSummaryGroup.COLLAPSED_COUNT
    val shown = if (expanded) group.notifications else group.notifications.take(collapsedCount)
    val hiddenCount = group.count - collapsedCount
    SegmentedCardGroup(modifier = modifier) {
        item { GroupHeader(group = group, onEvent = onEvent) }
        items(shown.withIndex().toList()) { (index, notification) ->
            NotificationSummaryItemRow(
                appLabel = if (group.count == 1) group.label else "${group.label} · ${index + 1}/${group.count}",
                notification = notification,
                nowMillis = nowMillis,
                onEvent = onEvent,
            )
        }
        if (hiddenCount > 0) {
            item {
                SettingsNavigationRow(
                    title = if (expanded) {
                        stringResource(R.string.glance_summary_show_less)
                    } else {
                        pluralStringResource(R.plurals.glance_summary_show_more, hiddenCount, hiddenCount)
                    },
                    onClick = { onEvent(NotificationSummaryEvent.GroupExpansionToggled(group.appId)) },
                )
            }
        }
    }
}

@Composable
private fun GroupHeader(group: NotificationSummaryGroup, onEvent: (NotificationSummaryEvent) -> Unit) {
    val work = stringResource(R.string.glance_summary_work)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceContainerHighest)
            .clickable(onClickLabel = stringResource(R.string.glance_summary_open_app), role = Role.Button) {
                onEvent(NotificationSummaryEvent.AppTapped(group.appId))
            }
            .semantics {
                heading()
                if (group.workProfile) stateDescription = work
            }
            .heightIn(min = Sizes.AppRowMinHeight)
            .padding(horizontal = Spacing.Large, vertical = Spacing.Small),
        horizontalArrangement = Arrangement.spacedBy(Spacing.Medium),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AppIcon(
            id = group.appId,
            label = group.label,
            badge = if (group.workProfile) {
                { ProfileBadge(painter = painterResource(DesignSystemR.drawable.designsystem_ic_work)) }
            } else {
                null
            },
        )
        Text(
            text = group.label,
            modifier = Modifier.weight(1f, fill = false),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        NotificationCountBadge(
            count = group.count.coerceAtMost(MAX_VISIBLE_BADGE_COUNT),
            exceedsCap = group.count > MAX_VISIBLE_BADGE_COUNT,
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
        )
    }
}

@Preview(widthDp = 360)
@Composable
private fun NotificationSummaryGroupSectionPreview() {
    DastLauncherTheme {
        NotificationSummaryGroupSection(
            group = NotificationSummaryPreviewData.groups.first { it.label == "Mail" },
            expanded = false,
            nowMillis = NotificationSummaryPreviewData.NOW_MILLIS,
            onEvent = {},
        )
    }
}

@Preview(widthDp = 360)
@Composable
private fun NotificationSummaryGroupSectionExpandedPreview() {
    DastLauncherTheme {
        NotificationSummaryGroupSection(
            group = NotificationSummaryPreviewData.groups.first { it.label == "Mail" },
            expanded = true,
            nowMillis = NotificationSummaryPreviewData.NOW_MILLIS,
            onEvent = {},
        )
    }
}
