package dev.sebesta.dastlauncher.feature.settings.ui

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import dev.sebesta.dastlauncher.core.gestures.GestureAction
import dev.sebesta.dastlauncher.feature.settings.GestureAppOption
import dev.sebesta.dastlauncher.feature.settings.R
import dev.sebesta.dastlauncher.feature.settings.optionFor

@Composable
internal fun GestureAction.label(apps: List<GestureAppOption>): String = when (this) {
    is GestureAction.OpenApp -> apps.optionFor(this)?.label ?: packageName
    else -> stringResource(labelRes() ?: R.string.settings_action_nothing)
}

@StringRes
internal fun GestureAction.labelRes(): Int? = when (this) {
    GestureAction.Nothing -> R.string.settings_action_nothing
    GestureAction.OpenSearch -> R.string.settings_action_open_search
    GestureAction.OpenAppList -> R.string.settings_action_open_app_list
    GestureAction.OpenWidgetPage -> R.string.settings_action_open_widget_page
    GestureAction.OpenHomeMenu -> R.string.settings_action_open_home_menu
    GestureAction.NotificationShade -> R.string.settings_action_notification_shade
    GestureAction.QuickSettings -> R.string.settings_action_quick_settings
    GestureAction.LockScreen -> R.string.settings_action_lock_screen
    GestureAction.OpenSettings -> R.string.settings_action_open_settings
    GestureAction.OpenAppSheet -> R.string.settings_action_open_app_sheet
    GestureAction.OpenAppInfo -> R.string.settings_action_open_app_info
    is GestureAction.OpenApp -> null
}
