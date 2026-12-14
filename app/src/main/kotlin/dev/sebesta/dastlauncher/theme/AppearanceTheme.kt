package dev.sebesta.dastlauncher.theme

import androidx.compose.runtime.Composable
import dev.sebesta.dastlauncher.core.designsystem.theme.AccentPreset
import dev.sebesta.dastlauncher.core.designsystem.theme.ColorSource
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.colorFromArgb
import dev.sebesta.dastlauncher.data.settings.AccentSource
import dev.sebesta.dastlauncher.data.settings.AppearanceSettings

/**
 * The theme for one appearance choice. Screens never read the appearance rows themselves: a change lands here once
 * and redraws everything (customisation spec rule 31).
 */
@Composable
internal fun AppearanceTheme(
    appearance: AppearanceSettings,
    content: @Composable () -> Unit,
) {
    DastLauncherTheme(
        themeMode = appearance.theme,
        useSystemFont = appearance.useSystemFont,
        fontSize = appearance.fontSize,
        colorSource = appearance.accent.toColorSource(),
        content = content,
    )
}

/** A preset this version does not know, which a newer version may have stored, reads as the first one. */
internal fun AccentSource.toColorSource(): ColorSource = when (this) {
    AccentSource.Wallpaper -> ColorSource.Wallpaper
    is AccentSource.Preset -> ColorSource.Seed((AccentPreset.named(name) ?: AccentPreset.entries.first()).seed)
    is AccentSource.Custom -> ColorSource.Seed(colorFromArgb(argb))
}
