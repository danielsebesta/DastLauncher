package dev.sebesta.dastlauncher.feature.glance.summary

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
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
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.ui.notifications.NotificationAccessExplanation
import dev.sebesta.dastlauncher.feature.glance.R

/**
 * The summary sheet's body without the modal wrapper, for previews and goldens: the access prompt while access is
 * off, an empty state when nothing is waiting, and otherwise a section per app, newest first, with the footer.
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
            // Inside the scroll, so the last group scrolls clear of the navigation bar instead of being cut at it.
            .navigationBarsPadding()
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
        if (state.accessGranted && !state.explanationShown) {
            NotificationSummaryFooter(nextSummaryMillis = state.nextSummaryMillis, onEvent = onEvent)
        }
    }
}

@Composable
private fun SummaryList(state: NotificationSummaryUiState, onEvent: (NotificationSummaryEvent) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.Medium)) {
        SummaryHeadline(state)
        state.groups.forEach { group ->
            key(group.appId) {
                NotificationSummaryGroupSection(
                    group = group,
                    expanded = group.appId in state.expanded,
                    nowMillis = state.nowMillis,
                    onEvent = onEvent,
                )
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
