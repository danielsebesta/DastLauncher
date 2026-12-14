package dev.sebesta.dastlauncher.feature.glance.summary

import android.text.format.DateUtils
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.Backdrop
import dev.sebesta.dastlauncher.core.designsystem.component.EmptyState
import dev.sebesta.dastlauncher.core.designsystem.component.InlineBanner
import dev.sebesta.dastlauncher.core.designsystem.component.SegmentedCardGroup
import dev.sebesta.dastlauncher.core.designsystem.component.items
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.ui.notifications.NotificationAccessExplanation
import dev.sebesta.dastlauncher.feature.glance.R

/**
 * The summary sheet's body without the modal wrapper, for previews and goldens: the access prompt while access is
 * off, an empty state when nothing is waiting, and otherwise one row per app, newest first.
 *
 * @param onOpenAccessSettings opens the system page where notification access is granted.
 * @param onOpenAppInfo opens DastLauncher's App info, where "Allow restricted settings" lives.
 */
@Composable
internal fun NotificationSummaryContent(
    state: NotificationSummaryUiState,
    onEvent: (NotificationSummaryEvent) -> Unit,
    modifier: Modifier = Modifier,
    onOpenAccessSettings: () -> Unit = {},
    onOpenAppInfo: () -> Unit = {},
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Spacing.Large, vertical = Spacing.Medium),
        verticalArrangement = Arrangement.spacedBy(Spacing.Large),
    ) {
        Text(
            text = stringResource(R.string.glance_summary_title),
            modifier = Modifier.semantics { heading() },
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        when {
            state.explanationShown -> NotificationAccessExplanation(
                onContinue = onOpenAccessSettings,
                onOpenAccess = onOpenAccessSettings,
                onOpenAppInfo = onOpenAppInfo,
                onNotNow = { onEvent(NotificationSummaryEvent.Dismissed) },
                outsideStore = state.outsideStore,
                accessGranted = state.accessGranted,
            )

            !state.accessGranted -> InlineBanner(
                message = stringResource(R.string.glance_summary_access_message),
                confirmLabel = stringResource(R.string.glance_summary_access_allow),
                onConfirm = { onEvent(NotificationSummaryEvent.AllowAccess) },
                dismissLabel = stringResource(R.string.glance_summary_access_not_now),
                onDismiss = { onEvent(NotificationSummaryEvent.Dismissed) },
            )

            state.groups.isEmpty() -> EmptyState(
                title = stringResource(R.string.glance_summary_empty_title),
                message = stringResource(R.string.glance_summary_empty_message),
                icon = rememberVectorPainter(Icons.Outlined.NotificationsNone),
                backdrop = Backdrop.Surface,
            )

            else -> SummaryList(state = state, onEvent = onEvent)
        }
    }
}

@Composable
private fun SummaryList(state: NotificationSummaryUiState, onEvent: (NotificationSummaryEvent) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.Medium)) {
        SummaryHeadline(state)
        SegmentedCardGroup {
            items(state.groups) { group ->
                NotificationSummaryRow(group = group, nowMillis = state.nowMillis, onEvent = onEvent)
            }
        }
    }
}

@Composable
private fun SummaryHeadline(state: NotificationSummaryUiState) {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.ExtraSmall)) {
        Text(
            text = pluralStringResource(
                R.plurals.glance_summary_apps,
                state.groups.size,
                pluralStringResource(R.plurals.glance_summary_notifications, state.total, state.total),
                state.groups.size,
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (state.openFailed) {
            Text(
                text = stringResource(R.string.glance_summary_open_failed),
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
            )
        }
    }
}

internal object NotificationSummaryPreviewData {
    const val NOW_MILLIS: Long = 10 * DateUtils.HOUR_IN_MILLIS
    private const val WORK_SERIAL = 10L

    val groups: List<NotificationSummaryGroup> = listOf(
        group("dev.example.chat", "Chat", count = 3, title = "Alice", minutesAgo = 2),
        group("dev.example.mail", "Mail", count = 12, title = "Weekly report from the planning team", minutesAgo = 45),
        group("dev.example.bank", "Bank", count = 1, title = null, minutesAgo = 90, clearable = false),
        group("dev.example.tasks", "Tasks", count = 2, title = "Review", minutesAgo = 300, workProfile = true),
    )

    private fun group(
        packageName: String,
        label: String,
        count: Int,
        title: String?,
        minutesAgo: Long,
        clearable: Boolean = true,
        workProfile: Boolean = false,
    ) = NotificationSummaryGroup(
        appId = AppEntryId(packageName, "$packageName.Main", if (workProfile) WORK_SERIAL else 0L),
        label = label,
        workProfile = workProfile,
        count = count,
        title = title,
        postedAtMillis = NOW_MILLIS - minutesAgo * DateUtils.MINUTE_IN_MILLIS,
        newestKey = "$packageName|newest",
        clearableKeys = if (clearable) List(count) { "$packageName|$it" } else emptyList(),
    )
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun NotificationSummaryContentPreview() {
    DastLauncherTheme {
        NotificationSummaryContent(
            state = NotificationSummaryUiState(
                open = true,
                accessGranted = true,
                groups = NotificationSummaryPreviewData.groups,
                nowMillis = NotificationSummaryPreviewData.NOW_MILLIS,
            ),
            onEvent = {},
        )
    }
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun NotificationSummaryEmptyPreview() {
    DastLauncherTheme {
        NotificationSummaryContent(
            state = NotificationSummaryUiState(open = true, accessGranted = true),
            onEvent = {},
        )
    }
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun NotificationSummaryAccessMissingPreview() {
    DastLauncherTheme {
        NotificationSummaryContent(
            state = NotificationSummaryUiState(open = true, accessGranted = false),
            onEvent = {},
        )
    }
}
