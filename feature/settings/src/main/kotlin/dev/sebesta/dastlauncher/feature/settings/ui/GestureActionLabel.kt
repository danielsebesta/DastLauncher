package dev.sebesta.dastlauncher.feature.settings.ui

import androidx.annotation.StringRes
import dev.sebesta.dastlauncher.core.gestures.GestureAction
import dev.sebesta.dastlauncher.feature.settings.R

/**
 * The name of a payload-less action, or null for [GestureAction.OpenApp], whose row value is the chosen
 * app's name instead (gestures spec rule 27).
 */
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
