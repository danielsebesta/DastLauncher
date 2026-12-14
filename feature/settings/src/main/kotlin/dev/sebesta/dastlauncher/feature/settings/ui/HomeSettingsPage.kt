package dev.sebesta.dastlauncher.feature.settings.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.data.settings.HomeRotation
import dev.sebesta.dastlauncher.data.settings.HomeSettings
import dev.sebesta.dastlauncher.feature.glance.GlanceClockStyle
import dev.sebesta.dastlauncher.feature.settings.R
import dev.sebesta.dastlauncher.feature.settings.SettingsEvent
import dev.sebesta.dastlauncher.feature.settings.SettingsUiState

/**
 * The Home rows this version can apply: the home role, which is also the way out to another launcher (settings spec
 * rule 12), the thumb side (rule 39), the glance clock style (the same choice the glance menu offers), the
 * favourite labels (rule 37), the rail with its tick (home and rail spec rules 19 and 30), the suggested most-used
 * apps (parity H5), sorting inside a letter by usage (parity L6), the rotation choice (parity T6) and hiding
 * the status bar (parity C10).
 */
@Composable
internal fun HomeSettingsPage(
    state: SettingsUiState,
    onEvent: (SettingsEvent) -> Unit,
    modifier: Modifier = Modifier,
    clockStyle: GlanceClockStyle = GlanceClockStyle.Default,
) {
    var choosingThumbSide by remember { mutableStateOf(false) }
    var choosingClockStyle by remember { mutableStateOf(false) }
    var choosingRotation by remember { mutableStateOf(false) }
    SettingsPageColumn(modifier = modifier) {
        HomeSettingsGroup(
            state = state,
            onEvent = onEvent,
            enabled = !state.isLoading,
            onChooseThumbSide = { choosingThumbSide = true },
            clockStyle = clockStyle,
            onChooseClockStyle = { choosingClockStyle = true },
            onChooseRotation = { choosingRotation = true },
        )
    }
    if (choosingThumbSide) {
        SettingsChoiceDialog(
            title = stringResource(R.string.settings_thumb_side_title),
            choices = ThumbSide.entries.map { SettingsChoice(it, stringResource(it.label())) },
            selected = state.home.thumbSide,
            onSelect = { side ->
                choosingThumbSide = false
                onEvent(SettingsEvent.ThumbSideSelected(side))
            },
            onDismiss = { choosingThumbSide = false },
        )
    }
    if (choosingClockStyle) {
        SettingsChoiceDialog(
            title = stringResource(R.string.settings_clock_style_title),
            choices = GlanceClockStyle.entries.map { SettingsChoice(it, stringResource(it.label())) },
            selected = clockStyle,
            onSelect = { style ->
                choosingClockStyle = false
                onEvent(SettingsEvent.GlanceClockStyleSelected(style))
            },
            onDismiss = { choosingClockStyle = false },
        )
    }
    if (choosingRotation) {
        SettingsChoiceDialog(
            title = stringResource(R.string.settings_rotation_title),
            choices = HomeRotation.entries.map { SettingsChoice(it, stringResource(it.label())) },
            selected = state.home.rotation,
            onSelect = { rotation ->
                choosingRotation = false
                onEvent(SettingsEvent.HomeRotationSelected(rotation))
            },
            onDismiss = { choosingRotation = false },
        )
    }
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun HomeSettingsPagePreview() {
    DastLauncherTheme {
        HomeSettingsPage(state = SettingsUiState(isHomeApp = true, isLoading = false), onEvent = {})
    }
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun HomeSettingsPageNotHomePreview() {
    DastLauncherTheme {
        HomeSettingsPage(
            state = SettingsUiState(
                home = HomeSettings(thumbSide = ThumbSide.Left, showFavouriteLabels = false, showRail = false),
                isHomeApp = false,
                isLoading = false,
            ),
            onEvent = {},
        )
    }
}
