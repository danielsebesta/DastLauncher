package dev.sebesta.dastlauncher.feature.settings.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.core.gestures.ConfigurableGesture
import dev.sebesta.dastlauncher.core.gestures.GestureAction
import dev.sebesta.dastlauncher.data.search.typed.WebEngine
import dev.sebesta.dastlauncher.feature.glance.GlanceClockStyle
import dev.sebesta.dastlauncher.feature.glance.clockstyle.labelRes
import dev.sebesta.dastlauncher.feature.settings.R
import dev.sebesta.dastlauncher.feature.settings.SettingsUiState
import dev.sebesta.dastlauncher.feature.settings.modes.ModesRootSummary
import dev.sebesta.dastlauncher.feature.settings.selectedIconSourcePreset

@Composable
internal fun SettingsSection.value(
    state: SettingsUiState,
    clockStyle: GlanceClockStyle,
    modes: ModesRootSummary,
): String = when (this) {
    SettingsSection.Theme, SettingsSection.Icons, SettingsSection.Text -> appearanceValue(state)

    SettingsSection.Rail -> railValue(state)

    SettingsSection.DastButton -> dastButtonValue(state)

    SettingsSection.Notifications -> notificationsValue(state)

    SettingsSection.Home -> stringResource(homeAppStatus(state.isHomeApp))

    SettingsSection.Glance -> joined(
        stringResource(R.string.settings_clock_style_title),
        stringResource(clockStyle.labelRes()),
    )

    SettingsSection.Modes -> modes.summaryText()

    SettingsSection.Gestures -> joined(stringResource(R.string.settings_gesture_swipe_up), swipeUpLabel(state))

    SettingsSection.Search -> (WebEngine.byId(state.webEngineId) ?: WebEngine.Default).displayName()

    SettingsSection.WhatsNew -> "${stringResource(R.string.settings_about_version)} ${state.appVersion}"

    else -> stringResource(checkNotNull(summary))
}

@Composable
private fun SettingsSection.appearanceValue(state: SettingsUiState): String = when (this) {
    SettingsSection.Theme -> joined(
        stringResource(state.appearance.theme.label()),
        listOf(
            stringResource(R.string.settings_wallpaper_dim_title),
            stringResource(R.string.settings_wallpaper_dim_value, state.appearance.homeDimPercent),
        ).joinToString(" "),
    )

    SettingsSection.Icons -> if (state.appearance.iconShape == AppIconShape.System) {
        iconSourceLabel(state)
    } else {
        joined(iconSourceLabel(state), stringResource(state.appearance.iconShape.label()))
    }

    else -> joined(currentFontLabel(state.appearance), currentLanguageName())
}

@Composable
private fun railValue(state: SettingsUiState): String = if (state.home.showRail) {
    joined(stringResource(R.string.settings_thumb_side_title), stringResource(state.home.thumbSide.label()))
} else {
    stringResource(R.string.settings_notifications_access_off)
}

@Composable
private fun dastButtonValue(state: SettingsUiState): String = if (state.home.dastButton.enabled) {
    state.home.dastButton.tap.label(state.gestureAppOptions)
} else {
    stringResource(R.string.settings_notifications_access_off)
}

@Composable
private fun notificationsValue(state: SettingsUiState): String = joined(
    stringResource(R.string.settings_notifications_access_title),
    stringResource(
        if (state.notificationAccessGranted) {
            R.string.settings_notifications_access_on
        } else {
            R.string.settings_notifications_access_off
        },
    ),
)

private fun joined(vararg parts: String): String = parts.joinToString(" \u00b7 ")

@Composable
internal fun iconSourceLabel(state: SettingsUiState): String {
    val selected = state.selectedIconPacks.firstOrNull()
    val preset = selectedIconSourcePreset(state.selectedIconPacks, state.appearance.materialSymbolsDefault)
    return state.installedIconPacks.firstOrNull { it.packageName == selected }?.label
        ?: stringResource(preset?.labelRes ?: R.string.settings_icon_pack_picker_heading)
}

@Composable
private fun swipeUpLabel(state: SettingsUiState): String {
    val action = state.gestures[ConfigurableGesture.SwipeUp]
    val app = (action as? GestureAction.OpenApp)?.let { target ->
        state.gestureAppOptions.firstOrNull {
            it.packageName == target.packageName &&
                it.activityName == target.activityName &&
                it.profile == target.profile
        }
    }
    return app?.label ?: stringResource(action.labelRes() ?: R.string.settings_action_open_app)
}
