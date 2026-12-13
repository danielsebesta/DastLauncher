package dev.sebesta.dastlauncher.data.settings

import androidx.datastore.preferences.core.Preferences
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

/** The slider's steps: a written dim lands on the nearest step inside the range, wherever it is stored. */
internal fun Int.toDimPercent(): Int {
    val step = AppearanceSettings.HOME_DIM_STEP_PERCENT
    val clamped = coerceIn(0, AppearanceSettings.MAX_HOME_DIM_PERCENT)
    return (clamped + step / 2) / step * step
}
