package dev.sebesta.dastlauncher.theme

import androidx.compose.runtime.Composable
import dev.sebesta.dastlauncher.core.designsystem.theme.AccentPreset
import dev.sebesta.dastlauncher.core.designsystem.theme.ColorSource
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.colorFromArgb
import dev.sebesta.dastlauncher.data.settings.AccentSource
import dev.sebesta.dastlauncher.data.settings.AppearanceSettings

@Composable
internal fun AppearanceTheme(
    appearance: AppearanceSettings,
    content: @Composable () -> Unit,
) {
    DastLauncherTheme(
        themeMode = appearance.theme,
        font = appearance.font,
        fontSize = appearance.fontSize,
        colorSource = appearance.accent.toColorSource(),
        content = content,
    )
}

internal fun AccentSource.toColorSource(): ColorSource = when (this) {
    AccentSource.Wallpaper -> ColorSource.Wallpaper
    is AccentSource.Preset -> ColorSource.Seed((AccentPreset.named(name) ?: AccentPreset.entries.first()).seed)
    is AccentSource.Custom -> ColorSource.Seed(colorFromArgb(argb))
}
