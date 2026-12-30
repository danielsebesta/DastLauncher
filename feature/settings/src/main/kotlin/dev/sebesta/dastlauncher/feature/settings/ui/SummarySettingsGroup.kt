package dev.sebesta.dastlauncher.feature.settings.ui

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.InlineBanner
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsSwitchRow
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.ui.notifications.NotificationAccessCard
import dev.sebesta.dastlauncher.data.settings.SummarySchedule
import dev.sebesta.dastlauncher.feature.glance.summary.digest.SummaryTimesGroup
import dev.sebesta.dastlauncher.feature.glance.summary.digest.rememberSummaryNotificationPermission
import dev.sebesta.dastlauncher.feature.settings.R
import dev.sebesta.dastlauncher.feature.settings.SettingsEvent
import dev.sebesta.dastlauncher.feature.settings.SettingsUiState
import dev.sebesta.dastlauncher.feature.settings.preview.SettingsPreviewData
import dev.sebesta.dastlauncher.feature.settings.search.SearchableSetting

@Composable
internal fun SummarySettingsGroup(
    state: SettingsUiState,
    onEvent: (SettingsEvent) -> Unit,
    onAllowNotificationAccess: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val schedule = state.summarySchedule
    var explaining by rememberSaveable { mutableStateOf(false) }
    var requestingQuiet by rememberSaveable { mutableStateOf(false) }
    var refused by rememberSaveable { mutableStateOf(false) }
    var accessCardDismissed by rememberSaveable { mutableStateOf(false) }
    val permission = rememberSummaryNotificationPermission { result ->
        refused = !result
        if (result) {
            val updated = if (requestingQuiet) schedule.copy(collectQuiet = true) else schedule.copy(enabled = true)
            onEvent(SettingsEvent.SummaryScheduleChanged(updated))
        }
    }
    var bannerDismissed by rememberSaveable(permission.granted) { mutableStateOf(false) }
    val active = schedule.enabled || schedule.collectQuiet
    val blocked = summaryBlockedBannerShown(refused, active, permission.granted, bannerDismissed)
    Column(modifier, verticalArrangement = Arrangement.spacedBy(Spacing.Small)) {
        SummarySwitches(schedule, enabled = !state.isLoading) { on, quiet ->
            if (on && (quiet || !permission.granted)) {
                requestingQuiet = quiet
                explaining = true
            } else {
                val updated = if (quiet) schedule.copy(collectQuiet = on) else schedule.copy(enabled = on)
                onEvent(SettingsEvent.SummaryScheduleChanged(updated))
            }
        }
        NotificationRulesRow(state.noticeApps, onEvent)
        if (blocked) {
            SummaryBlockedBanner(
                onDismiss = {
                    refused = false
                    bannerDismissed = true
                },
            )
        }
        if (active && !state.notificationAccessGranted && !accessCardDismissed) {
            NotificationAccessCard(
                onAllow = onAllowNotificationAccess,
                onNotNow = { accessCardDismissed = true },
                modifier = Modifier.padding(horizontal = Spacing.Large),
            )
        }
        if (schedule.enabled) {
            SummaryTimesSection(schedule = schedule, enabled = !state.isLoading, onEvent = onEvent)
        }
    }
    if (explaining) {
        SummaryPermissionDialog(
            quiet = requestingQuiet,
            onExplain = {
                explaining = false
                permission.request()
            },
            onNotNow = { explaining = false },
        )
    }
}

@Composable
private fun SummarySwitches(schedule: SummarySchedule, enabled: Boolean, onChange: (Boolean, Boolean) -> Unit) {
    SettingsCardGroup {
        setting(SearchableSetting.NotificationSummary) {
            SettingsSwitchRow(
                title = stringResource(R.string.settings_summary_enabled_title),
                checked = schedule.enabled,
                onCheckedChange = { onChange(it, false) },
                enabled = enabled,
            )
        }
        setting(SearchableSetting.QuietNotifications) {
            SettingsSwitchRow(
                title = stringResource(R.string.settings_summary_quiet_title),
                checked = schedule.collectQuiet,
                enabled = enabled,
                onCheckedChange = { onChange(it, true) },
            )
        }
    }
}

internal fun summaryBlockedBannerShown(
    refused: Boolean,
    scheduleOn: Boolean,
    granted: Boolean,
    dismissed: Boolean,
): Boolean = !granted && !dismissed && (refused || scheduleOn)

@Composable
private fun SummaryBlockedBanner(onDismiss: () -> Unit) {
    val context = LocalContext.current
    InlineBanner(
        message = stringResource(R.string.settings_summary_blocked_message),
        confirmLabel = stringResource(R.string.settings_summary_blocked_open),
        onConfirm = { context.openNotificationSettings() },
        dismissLabel = stringResource(R.string.settings_summary_blocked_dismiss),
        onDismiss = onDismiss,
        modifier = Modifier.padding(horizontal = Spacing.Large),
    )
}

@Composable
private fun SummaryTimesSection(
    schedule: SummarySchedule,
    enabled: Boolean,
    onEvent: (SettingsEvent) -> Unit,
) {
    SettingAnchor(SearchableSetting.NotificationSummaryTimes) {
        SettingsGroup(heading = stringResource(R.string.settings_summary_times_title)) {
            SummaryTimesGroup(
                schedule = schedule,
                onChange = { onEvent(SettingsEvent.SummaryScheduleChanged(it)) },
                modifier = Modifier.padding(horizontal = Spacing.Large),
                enabled = enabled,
                containerColor = MaterialTheme.colorScheme.surfaceContainer,
            )
        }
    }
}

@Composable
private fun SummaryPermissionDialog(onExplain: () -> Unit, onNotNow: () -> Unit, quiet: Boolean = false) {
    AlertDialog(
        onDismissRequest = onNotNow,
        title = {
            val title = if (quiet) R.string.settings_summary_quiet_title else R.string.settings_summary_permission_title
            Text(stringResource(title))
        },
        text = {
            Text(
                stringResource(
                    if (quiet) R.string.settings_summary_quiet_detail else R.string.settings_summary_permission_message,
                ),
            )
        },
        confirmButton = {
            TextButton(onClick = onExplain) {
                Text(text = stringResource(R.string.settings_summary_permission_continue))
            }
        },
        dismissButton = {
            TextButton(onClick = onNotNow) {
                Text(text = stringResource(R.string.settings_summary_permission_not_now))
            }
        },
    )
}

private fun Context.openNotificationSettings() {
    val page = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
    try {
        startActivity(page)
    } catch (_: ActivityNotFoundException) {
        startActivity(Intent(Settings.ACTION_SETTINGS))
    }
}

@Preview(widthDp = 360)
@Composable
private fun SummaryPermissionDialogPreview() {
    DastLauncherTheme { SummaryPermissionDialog(onExplain = {}, onNotNow = {}) }
}

@Preview(widthDp = 360)
@Composable
private fun SummarySettingsGroupOffPreview() {
    DastLauncherTheme {
        SummarySettingsGroup(
            state = SettingsPreviewData.notifications,
            onEvent = {},
            onAllowNotificationAccess = {},
        )
    }
}

@Preview(widthDp = 360)
@Composable
private fun SummarySettingsGroupOnPreview() {
    DastLauncherTheme {
        SummarySettingsGroup(
            state = SettingsPreviewData.notificationsSummaryOn,
            onEvent = {},
            onAllowNotificationAccess = {},
        )
    }
}
