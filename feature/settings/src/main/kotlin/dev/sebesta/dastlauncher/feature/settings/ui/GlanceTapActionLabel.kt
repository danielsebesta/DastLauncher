package dev.sebesta.dastlauncher.feature.settings.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import dev.sebesta.dastlauncher.feature.glance.GlanceTapAction
import dev.sebesta.dastlauncher.feature.settings.GestureAppOption
import dev.sebesta.dastlauncher.feature.settings.R

@Composable
internal fun GlanceTapAction.label(options: List<GestureAppOption>): String = when (this) {
    GlanceTapAction.Nothing -> stringResource(R.string.settings_action_nothing)

    GlanceTapAction.OpenClockApp -> stringResource(R.string.settings_tap_clock_app)

    GlanceTapAction.OpenCalendar -> stringResource(R.string.settings_tap_calendar_app)

    GlanceTapAction.OpenSearch -> stringResource(R.string.settings_action_open_search)

    GlanceTapAction.LockScreen -> stringResource(R.string.settings_action_lock_screen)

    is GlanceTapAction.OpenApp -> options.firstOrNull { option ->
        option.packageName == packageName && option.activityName == activityName
    }?.label ?: packageName
}
