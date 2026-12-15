package dev.sebesta.dastlauncher.feature.settings.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.feature.glance.GlanceTapAction
import dev.sebesta.dastlauncher.feature.settings.R

/**
 * The picker behind "Clock tap opens" and "Date tap opens" (glance spec section 4): the two system apps, any app
 * from the index, the home's search, the lock screen while its service is on, and nothing. "Lock screen" is only
 * offered when the accessibility lock service is enabled; picking "Open an app" continues into the app picker.
 */
@Composable
internal fun TapActionPickerDialog(
    title: String,
    selected: GlanceTapAction,
    lockServiceEnabled: Boolean,
    onSelect: (TapActionChoice) -> Unit,
    onDismiss: () -> Unit,
) {
    val selectedChoice = when (selected) {
        is GlanceTapAction.OpenApp -> TapActionChoice.OpenApp
        else -> TapActionChoice.Fixed(selected)
    }
    val choices = buildList {
        add(TapActionChoice.Fixed(GlanceTapAction.OpenClockApp) to R.string.settings_tap_clock_app)
        add(TapActionChoice.Fixed(GlanceTapAction.OpenCalendar) to R.string.settings_tap_calendar_app)
        add(TapActionChoice.OpenApp to R.string.settings_action_open_app)
        add(TapActionChoice.Fixed(GlanceTapAction.OpenSearch) to R.string.settings_action_open_search)
        if (lockServiceEnabled) {
            add(TapActionChoice.Fixed(GlanceTapAction.LockScreen) to R.string.settings_action_lock_screen)
        }
        add(TapActionChoice.Fixed(GlanceTapAction.Nothing) to R.string.settings_action_nothing)
    }.map { (choice, label) -> SettingsChoice(choice, stringResource(label)) }
    SettingsChoiceDialog(
        title = title,
        choices = choices,
        selected = selectedChoice,
        onSelect = onSelect,
        onDismiss = onDismiss,
    )
}

@Preview
@Composable
private fun TapActionPickerDialogPreview() {
    DastLauncherTheme {
        TapActionPickerDialog(
            title = stringResource(R.string.settings_clock_tap_title),
            selected = GlanceTapAction.OpenCalendar,
            lockServiceEnabled = true,
            onSelect = {},
            onDismiss = {},
        )
    }
}
