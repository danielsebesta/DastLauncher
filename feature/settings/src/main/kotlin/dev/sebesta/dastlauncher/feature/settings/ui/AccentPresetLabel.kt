package dev.sebesta.dastlauncher.feature.settings.ui

import androidx.annotation.StringRes
import dev.sebesta.dastlauncher.core.designsystem.theme.AccentPreset
import dev.sebesta.dastlauncher.feature.settings.R

/** The name of each preset swatch. */
@StringRes
internal fun AccentPreset.label(): Int = when (this) {
    AccentPreset.Blue -> R.string.settings_accent_preset_blue
    AccentPreset.Teal -> R.string.settings_accent_preset_teal
    AccentPreset.Green -> R.string.settings_accent_preset_green
    AccentPreset.Amber -> R.string.settings_accent_preset_amber
    AccentPreset.Orange -> R.string.settings_accent_preset_orange
    AccentPreset.Red -> R.string.settings_accent_preset_red
    AccentPreset.Rose -> R.string.settings_accent_preset_rose
    AccentPreset.Violet -> R.string.settings_accent_preset_violet
}
