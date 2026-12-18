package dev.sebesta.dastlauncher.data.settings

import androidx.datastore.preferences.core.Preferences
import dev.sebesta.dastlauncher.core.designsystem.theme.FontSize
import dev.sebesta.dastlauncher.core.designsystem.theme.LauncherFont
import dev.sebesta.dastlauncher.core.model.ThumbSide

internal const val WALLPAPER = "wallpaper"
internal const val PRESET = "preset"
internal const val CUSTOM = "custom"

internal fun Preferences.accent(): AccentSource = when (get(StoredKeys.AccentSource)) {
    PRESET -> get(StoredKeys.PresetAccent)?.let { AccentSource.Preset(it) } ?: AccentSource.Wallpaper
    CUSTOM -> get(StoredKeys.CustomAccent)?.let { AccentSource.Custom(it) } ?: AccentSource.Wallpaper
    else -> AccentSource.Wallpaper
}

internal fun String?.toThumbSide(): ThumbSide =
    ThumbSide.entries.firstOrNull { it.name.equals(this, ignoreCase = true) } ?: ThumbSide.Right

internal fun HomeRotation.toStoredValue(): String = when (this) {
    HomeRotation.FollowSystem -> "follow_system"
    HomeRotation.PortraitOnly -> "portrait_only"
}

/** A stored rotation this version does not know reads as the system default, like an unreadable thumb side. */
internal fun String?.toHomeRotation(): HomeRotation = when (this) {
    "portrait_only" -> HomeRotation.PortraitOnly
    else -> HomeRotation.FollowSystem
}

/** A stored font size this version does not know reads as the default, like an unreadable rotation. */
internal fun String?.toFontSize(): FontSize = FontSize.fromKey(this?.lowercase())

/**
 * The family the two stores hold together (parity C7): the platform choice kept by `:core:datastore` wins over the
 * bundled family this module stores, and a family name this version does not know reads as the default Allo.
 */
internal fun Preferences.launcherFont(systemFont: Boolean): LauncherFont =
    if (systemFont) LauncherFont.System else LauncherFont.fromKey(get(StoredKeys.FontFamily))

/**
 * The stored custom-font reference; either key missing or blank means no custom font is chosen. A file name that
 * is not a plain stored name (a path, a dot segment) also reads as no custom font, so a planted or
 * backup-restored reference can never name a file outside the fonts directory.
 */
internal fun Preferences.customFont(): CustomFont? {
    val fileName = get(StoredKeys.CustomFontFile)?.takeIf { it.isStoredCustomFontFileName() } ?: return null
    val displayName = get(StoredKeys.CustomFontName)?.takeIf { it.isNotBlank() }
    return CustomFont(fileName = fileName, displayName = displayName)
}

/** The slider's steps: a written dim lands on the nearest step inside the range, wherever it is stored. */
internal fun Int.toDimPercent(): Int {
    val step = AppearanceSettings.HOME_DIM_STEP_PERCENT
    val clamped = coerceIn(0, AppearanceSettings.MAX_HOME_DIM_PERCENT)
    return (clamped + step / 2) / step * step
}

internal fun Preferences.iconTweaks(): IconTweaks = IconTweaks(
    deriveGlyph = get(StoredKeys.IconDeriveGlyph) ?: false,
    contrastPercent = (get(StoredKeys.IconContrast) ?: 0).coerceIn(0, IconTweaks.MAX_CONTRAST_PERCENT),
    invert = get(StoredKeys.IconInvert) ?: false,
)
