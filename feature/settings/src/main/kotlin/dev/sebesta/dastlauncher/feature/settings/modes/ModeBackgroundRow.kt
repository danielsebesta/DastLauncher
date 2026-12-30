package dev.sebesta.dastlauncher.feature.settings.modes

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsNavigationRow
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.model.ModeBackground
import dev.sebesta.dastlauncher.feature.settings.R
import dev.sebesta.dastlauncher.feature.settings.ui.SettingsChoice
import dev.sebesta.dastlauncher.feature.settings.ui.SettingsChoiceDialog

@Composable
internal fun ModeBackgroundRow(selected: ModeBackground, onSelect: (ModeBackground) -> Unit, highlighted: Boolean) {
    var open by rememberSaveable { mutableStateOf(false) }
    val title = stringResource(R.string.settings_mode_background)
    SettingsNavigationRow(
        title = title,
        summary = stringResource(selected.label()),
        highlighted = highlighted,
        onClick = { open = true },
        showChevron = true,
    )
    if (open) {
        SettingsChoiceDialog(
            title = title,
            choices = ModeBackground.entries.map { SettingsChoice(it, stringResource(it.label())) },
            selected = selected,
            onSelect = {
                onSelect(it)
                open = false
            },
            onDismiss = { open = false },
        )
    }
}

private fun ModeBackground.label() = when (this) {
    ModeBackground.Wallpaper -> R.string.settings_mode_wallpaper
    ModeBackground.Black -> R.string.settings_mode_black
    ModeBackground.Surface -> R.string.settings_mode_surface
    ModeBackground.Slate -> R.string.settings_mode_slate
    ModeBackground.Moss -> R.string.settings_mode_moss
    ModeBackground.Clay -> R.string.settings_mode_clay
}

@Preview
@Composable
private fun ModeBackgroundRowPreview() {
    DastLauncherTheme { ModeBackgroundRow(ModeBackground.Wallpaper, {}, false) }
}
