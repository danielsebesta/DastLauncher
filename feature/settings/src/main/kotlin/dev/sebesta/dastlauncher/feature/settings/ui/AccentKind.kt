package dev.sebesta.dastlauncher.feature.settings.ui

import androidx.annotation.StringRes
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import dev.sebesta.dastlauncher.core.designsystem.theme.AccentPreset
import dev.sebesta.dastlauncher.data.settings.AccentSource
import dev.sebesta.dastlauncher.feature.settings.R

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

internal fun AccentKind.firstAccent(wallpaperPrimary: Color? = null): AccentSource = when (this) {
    AccentKind.Wallpaper -> AccentSource.Wallpaper
    AccentKind.Preset -> AccentSource.Preset(AccentPreset.entries.first().name)
    AccentKind.Custom -> AccentSource.Custom(firstAccentArgb(wallpaperPrimary))
}

internal fun firstAccentArgb(wallpaperPrimary: Color? = null): Int =
    wallpaperPrimary?.toOpaqueArgb() ?: AccentPreset.entries.first().seed.toArgb()

private fun Color.toOpaqueArgb(): Int = (toArgb() and RGB_MASK) or OPAQUE

private const val RGB_MASK = 0xFFFFFF
private const val OPAQUE = 0xFF000000.toInt()
