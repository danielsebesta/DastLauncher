package dev.sebesta.dastlauncher.feature.settings.ui

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsSwitchRow
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsValueRow
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.ui.notifications.NotificationAccessExplanation
import dev.sebesta.dastlauncher.data.notifications.NotificationAccessPages
import dev.sebesta.dastlauncher.feature.settings.R
import dev.sebesta.dastlauncher.feature.settings.SettingsEvent
import dev.sebesta.dastlauncher.feature.settings.SettingsUiState
import dev.sebesta.dastlauncher.feature.settings.preview.SettingsPreviewData
import dev.sebesta.dastlauncher.feature.settings.search.SearchableSetting

/**
 * The notifications section (settings spec rule 25): the notification access row with its explanation sheet, the
 * Do Not Disturb switch home already honours, and the scheduled notification summary. The spec's remaining rows —
 * previews under favourites, silent notifications and media controls — wait on stores in the notifications and media
 * data modules.
 */
@Composable
internal fun NotificationsSettingsPage(
    state: SettingsUiState,
    onEvent: (SettingsEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var showAccessExplanation by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(state.notificationAccessGranted) {
        if (state.notificationAccessGranted) showAccessExplanation = false
    }
    val enabled = !state.isLoading
    SettingsPageColumn(modifier = modifier) {
        SettingsGroup(stringResource(R.string.settings_notifications_group_previews)) {
            SettingsCardGroup {
                setting(SearchableSetting.NotificationAccess) {
                    SettingsValueRow(
                        title = stringResource(R.string.settings_notifications_access_title),
                        value = stringResource(
                            if (state.notificationAccessGranted) {
                                R.string.settings_notifications_access_on
                            } else {
                                R.string.settings_notifications_access_off
                            },
                        ),
                        onClick = {
                            if (state.notificationAccessGranted) {
                                context.startOrSettings(NotificationAccessPages.access(context))
                            } else {
                                showAccessExplanation = true
                            }
                        },
                        enabled = enabled,
                    )
                }
                setting(SearchableSetting.RespectDoNotDisturb) {
                    SettingsSwitchRow(
                        title = stringResource(R.string.settings_notifications_dnd_title),
                        summary = stringResource(R.string.settings_notifications_dnd_summary),
                        checked = state.respectDoNotDisturb,
                        onCheckedChange = { onEvent(SettingsEvent.RespectDoNotDisturbChanged(it)) },
                        enabled = enabled,
                    )
                }
            }
        }
        SummarySettingsGroup(state = state, onEvent = onEvent)
    }
    if (showAccessExplanation) {
        ExplanationSheet(onDismiss = { showAccessExplanation = false }) {
            NotificationAccessExplanation(
                onContinue = {
                    showAccessExplanation = false
                    context.startOrSettings(NotificationAccessPages.access(context))
                },
                onOpenAccess = { context.startOrSettings(NotificationAccessPages.access(context)) },
                onOpenAppInfo = { context.startOrSettings(NotificationAccessPages.appInfo(context)) },
                onNotNow = { showAccessExplanation = false },
                outsideStore = state.notificationAccessOutsideStore,
                accessGranted = state.notificationAccessGranted,
            )
        }
    }
}

/** A device without the page falls back to the general settings, so the user is never left on a dead tap. */
private fun Context.startOrSettings(intent: Intent) {
    try {
        startActivity(intent)
    } catch (_: ActivityNotFoundException) {
        startActivity(Intent(Settings.ACTION_SETTINGS))
    }
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun NotificationsSettingsPagePreview() {
    DastLauncherTheme { NotificationsSettingsPage(state = SettingsPreviewData.notifications, onEvent = {}) }
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun NotificationsSettingsPageAccessOnPreview() {
    DastLauncherTheme {
        NotificationsSettingsPage(
            state = SettingsPreviewData.notifications.copy(notificationAccessGranted = true),
            onEvent = {},
        )
    }
}
