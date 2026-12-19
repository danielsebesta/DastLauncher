package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.FlashlightOff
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
import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.data.settings.DastButtonAction
import dev.sebesta.dastlauncher.feature.home.R

internal fun DastButtonAction.icon(torchOn: Boolean? = false): ImageVector = when (this) {
    DastButtonAction.Flashlight -> when (torchOn) {
        true -> Icons.Filled.FlashlightOn
        false -> Icons.Outlined.FlashlightOff
        null -> Icons.Outlined.FlashlightOn
    }

    else -> GLYPHS[this] ?: Icons.Outlined.Apps
}

@Composable
internal fun DastButtonAction.label(app: AppEntry? = null): String = when (this) {
    DastButtonAction.Flashlight -> stringResource(R.string.home_quickpick_flashlight)

    is DastButtonAction.OpenApp -> app?.let { stringResource(R.string.home_dast_open_app, it.label) }
        ?: stringResource(R.string.home_dast_open_an_app)

    is DastButtonAction.Shortcut -> app?.let { stringResource(R.string.home_dast_shortcut_of, it.label) }
        ?: stringResource(R.string.home_dast_shortcut)

    else -> stringResource(NAMES.getValue(this))
}

private val GLYPHS: Map<DastButtonAction, ImageVector> = mapOf(
    DastButtonAction.Search to Icons.Outlined.Search,
    DastButtonAction.Camera to Icons.Outlined.PhotoCamera,
    DastButtonAction.NotificationSummary to Icons.Outlined.Notifications,
    DastButtonAction.QuickActions to Icons.Outlined.GridView,
    DastButtonAction.LockScreen to Icons.Outlined.Lock,
    DastButtonAction.NotificationShade to Icons.Outlined.SwipeDown,
    DastButtonAction.AddWidget to Icons.Outlined.Widgets,
    DastButtonAction.OpenSettings to Icons.Outlined.Settings,
    DastButtonAction.Calculator to Icons.Outlined.Calculate,
    DastButtonAction.Alarms to Icons.Outlined.Alarm,
    DastButtonAction.Calendar to Icons.Outlined.CalendarMonth,
    DastButtonAction.VoiceAssistant to Icons.Outlined.Mic,
    DastButtonAction.Nothing to Icons.Outlined.Block,
)

private val NAMES: Map<DastButtonAction, Int> = mapOf(
    DastButtonAction.Search to R.string.home_action_search,
    DastButtonAction.Camera to R.string.home_action_camera,
    DastButtonAction.NotificationSummary to R.string.home_dast_notification_summary,
    DastButtonAction.QuickActions to R.string.home_corner_actions,
    DastButtonAction.LockScreen to R.string.home_action_lock_screen,
    DastButtonAction.NotificationShade to R.string.home_dast_notification_shade,
    DastButtonAction.AddWidget to R.string.home_action_add_widget,
    DastButtonAction.OpenSettings to R.string.home_dast_settings,
    DastButtonAction.Calculator to R.string.home_dast_calculator,
    DastButtonAction.Alarms to R.string.home_dast_alarms,
    DastButtonAction.Calendar to R.string.home_dast_calendar,
    DastButtonAction.VoiceAssistant to R.string.home_dast_voice_assistant,
    DastButtonAction.Nothing to R.string.home_dast_nothing,
)
