package dev.sebesta.dastlauncher.feature.settings.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.FlashlightOn
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SwipeDown
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import dev.sebesta.dastlauncher.data.settings.DastButtonAction
import dev.sebesta.dastlauncher.feature.settings.GestureAppOption
import dev.sebesta.dastlauncher.feature.settings.R
import dev.sebesta.dastlauncher.feature.settings.optionFor

internal data class DastButtonActionLook(val title: Int, val icon: ImageVector, val description: Int? = null)

@Composable
internal fun DastButtonAction.label(apps: List<GestureAppOption>): String = when (this) {
    is DastButtonAction.OpenApp -> apps.optionFor(target)?.label ?: stringResource(R.string.settings_dast_action_app)

    is DastButtonAction.Shortcut -> apps.optionFor(app)?.label
        ?.let { stringResource(R.string.settings_dast_action_shortcut_of, it) }
        ?: stringResource(R.string.settings_dast_action_shortcut)

    else -> stringResource(look().title)
}

internal fun DastButtonAction.look(): DastButtonActionLook = LOOKS[this] ?: APP_LOOK

private val APP_LOOK = DastButtonActionLook(R.string.settings_dast_action_app, Icons.Outlined.Apps)

private val LOOKS: Map<DastButtonAction, DastButtonActionLook> = mapOf(
    DastButtonAction.Search to DastButtonActionLook(R.string.settings_dast_action_search, Icons.Outlined.Search),
    DastButtonAction.Flashlight to
        DastButtonActionLook(R.string.settings_dast_action_flashlight, Icons.Outlined.FlashlightOn),
    DastButtonAction.Camera to DastButtonActionLook(R.string.settings_dast_action_camera, Icons.Outlined.PhotoCamera),
    DastButtonAction.NotificationSummary to DastButtonActionLook(
        R.string.settings_dast_action_notification_summary,
        Icons.Outlined.Notifications,
        R.string.settings_dast_action_notification_summary_summary,
    ),
    DastButtonAction.QuickActions to DastButtonActionLook(
        R.string.settings_dast_action_quick_actions,
        Icons.Outlined.GridView,
        R.string.settings_dast_action_quick_actions_summary,
    ),
    DastButtonAction.LockScreen to DastButtonActionLook(R.string.settings_dast_action_lock_screen, Icons.Outlined.Lock),
    DastButtonAction.NotificationShade to
        DastButtonActionLook(R.string.settings_dast_action_notification_shade, Icons.Outlined.SwipeDown),
    DastButtonAction.AddWidget to DastButtonActionLook(
        R.string.settings_dast_action_add_widget,
        Icons.Outlined.Widgets,
    ),
    DastButtonAction.OpenSettings to
        DastButtonActionLook(R.string.settings_dast_action_settings, Icons.Outlined.Settings),
    DastButtonAction.Calculator to
        DastButtonActionLook(R.string.settings_dast_action_calculator, Icons.Outlined.Calculate),
    DastButtonAction.Alarms to DastButtonActionLook(R.string.settings_dast_action_alarms, Icons.Outlined.Alarm),
    DastButtonAction.Calendar to
        DastButtonActionLook(R.string.settings_dast_action_calendar, Icons.Outlined.CalendarMonth),
    DastButtonAction.VoiceAssistant to
        DastButtonActionLook(R.string.settings_dast_action_voice_assistant, Icons.Outlined.Mic),
    DastButtonAction.Nothing to DastButtonActionLook(R.string.settings_dast_action_nothing, Icons.Outlined.Block),
)
