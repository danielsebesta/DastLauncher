package dev.sebesta.dastlauncher.feature.settings.ui

import androidx.annotation.StringRes
import androidx.compose.ui.graphics.toArgb
import dev.sebesta.dastlauncher.core.designsystem.theme.AccentPreset
import dev.sebesta.dastlauncher.data.settings.AccentSource
import dev.sebesta.dastlauncher.feature.settings.R

/** The three places an accent can come from (customisation spec rule 10). */
internal enum class AccentKind(@StringRes val label: Int) {
    Wallpaper(R.string.settings_accent_source_wallpaper),
    Preset(R.string.settings_accent_source_preset),
    Custom(R.string.settings_accent_source_custom),
}

internal fun AccentSource.kind(): AccentKind = when (this) {
    AccentSource.Wallpaper -> AccentKind.Wallpaper
    is AccentSource.Preset -> AccentKind.Preset
    is AccentSource.Custom -> AccentKind.Custom
}

/** The accent a source starts with when the user switches to it, so the screen never shows an empty choice. */
internal fun AccentKind.firstAccent(): AccentSource = when (this) {
    AccentKind.Wallpaper -> AccentSource.Wallpaper
    AccentKind.Preset -> AccentSource.Preset(AccentPreset.entries.first().name)
    AccentKind.Custom -> AccentSource.Custom(firstAccentArgb())
}

/** The colour a custom accent starts with: the first preset, which the spec names when no wallpaper colour exists. */
internal fun firstAccentArgb(): Int = AccentPreset.entries.first().seed.toArgb()
