package dev.sebesta.dastlauncher.feature.settings.ui

import androidx.annotation.StringRes
import dev.sebesta.dastlauncher.data.settings.ThemePreset
import dev.sebesta.dastlauncher.feature.settings.R

/** The name of each ready-made theme; the catalogue itself stays free of resources. */
@StringRes
internal fun ThemePreset.label(): Int = when (this) {
    ThemePreset.Calm -> R.string.settings_theme_preset_calm
    ThemePreset.Midnight -> R.string.settings_theme_preset_midnight
    ThemePreset.Paper -> R.string.settings_theme_preset_paper
    ThemePreset.Sunset -> R.string.settings_theme_preset_sunset
    ThemePreset.Forest -> R.string.settings_theme_preset_forest
    ThemePreset.Mono -> R.string.settings_theme_preset_mono
}
