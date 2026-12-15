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
import dev.sebesta.dastlauncher.core.gestures.GestureAction
import dev.sebesta.dastlauncher.data.settings.DastButtonAction
import dev.sebesta.dastlauncher.feature.settings.GestureAppOption
import dev.sebesta.dastlauncher.feature.settings.R

/** How Settings shows one fixed Dast Button action: its name, one line on what it does, and its glyph. */
internal data class DastButtonActionLook(val title: Int, val description: Int, val icon: ImageVector)

/**
 * The name a Dast Button action goes by in Settings; an app action names its app once the index has it, and a
 * shortcut names the app it belongs to.
 */
@Composable
internal fun DastButtonAction.label(apps: List<GestureAppOption>): String = when (this) {
    is DastButtonAction.OpenApp -> apps.labelOf(target) ?: stringResource(R.string.settings_dast_action_app)

    is DastButtonAction.Shortcut -> apps.labelOf(app)
        ?.let { stringResource(R.string.settings_dast_action_shortcut_of, it) }
        ?: stringResource(R.string.settings_dast_action_shortcut)

    else -> stringResource(look().title)
}

private fun List<GestureAppOption>.labelOf(target: GestureAction.OpenApp): String? = firstOrNull { option ->
    option.packageName == target.packageName &&
        option.activityName == target.activityName &&
        option.profile == target.profile
}?.label

/** The look of [this]; an app or a shortcut, which Settings shows by name, takes the app picker's look. */
internal fun DastButtonAction.look(): DastButtonActionLook = LOOKS[this] ?: APP_LOOK

private val APP_LOOK = DastButtonActionLook(
    R.string.settings_dast_action_app,
    R.string.settings_dast_action_app_summary,
    Icons.Outlined.Apps,
)

private val LOOKS: Map<DastButtonAction, DastButtonActionLook> = mapOf(
    DastButtonAction.Search to DastButtonActionLook(
        R.string.settings_dast_action_search,
        R.string.settings_dast_action_search_summary,
        Icons.Outlined.Search,
    ),
    DastButtonAction.Flashlight to DastButtonActionLook(
        R.string.settings_dast_action_flashlight,
        R.string.settings_dast_action_flashlight_summary,
        Icons.Outlined.FlashlightOn,
    ),
    DastButtonAction.Camera to DastButtonActionLook(
        R.string.settings_dast_action_camera,
        R.string.settings_dast_action_camera_summary,
        Icons.Outlined.PhotoCamera,
    ),
    DastButtonAction.NotificationSummary to DastButtonActionLook(
        R.string.settings_dast_action_notification_summary,
        R.string.settings_dast_action_notification_summary_summary,
        Icons.Outlined.Notifications,
    ),
    DastButtonAction.QuickActions to DastButtonActionLook(
        R.string.settings_dast_action_quick_actions,
        R.string.settings_dast_action_quick_actions_summary,
        Icons.Outlined.GridView,
    ),
    DastButtonAction.LockScreen to DastButtonActionLook(
        R.string.settings_dast_action_lock_screen,
        R.string.settings_dast_action_lock_screen_summary,
        Icons.Outlined.Lock,
    ),
    DastButtonAction.NotificationShade to DastButtonActionLook(
        R.string.settings_dast_action_notification_shade,
        R.string.settings_dast_action_notification_shade_summary,
        Icons.Outlined.SwipeDown,
    ),
    DastButtonAction.AddWidget to DastButtonActionLook(
        R.string.settings_dast_action_add_widget,
        R.string.settings_dast_action_add_widget_summary,
        Icons.Outlined.Widgets,
    ),
    DastButtonAction.OpenSettings to DastButtonActionLook(
        R.string.settings_dast_action_settings,
        R.string.settings_dast_action_settings_summary,
        Icons.Outlined.Settings,
    ),
    DastButtonAction.Calculator to DastButtonActionLook(
        R.string.settings_dast_action_calculator,
        R.string.settings_dast_action_calculator_summary,
        Icons.Outlined.Calculate,
    ),
    DastButtonAction.Alarms to DastButtonActionLook(
        R.string.settings_dast_action_alarms,
        R.string.settings_dast_action_alarms_summary,
        Icons.Outlined.Alarm,
    ),
    DastButtonAction.Calendar to DastButtonActionLook(
        R.string.settings_dast_action_calendar,
        R.string.settings_dast_action_calendar_summary,
        Icons.Outlined.CalendarMonth,
    ),
    DastButtonAction.VoiceAssistant to DastButtonActionLook(
        R.string.settings_dast_action_voice_assistant,
        R.string.settings_dast_action_voice_assistant_summary,
        Icons.Outlined.Mic,
    ),
    DastButtonAction.Nothing to DastButtonActionLook(
        R.string.settings_dast_action_nothing,
        R.string.settings_dast_action_nothing_summary,
        Icons.Outlined.Block,
    ),
)
