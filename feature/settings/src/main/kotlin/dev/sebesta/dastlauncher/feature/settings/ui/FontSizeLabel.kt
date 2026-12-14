package dev.sebesta.dastlauncher.feature.settings.ui

import androidx.annotation.StringRes
import dev.sebesta.dastlauncher.core.designsystem.theme.FontSize
import dev.sebesta.dastlauncher.feature.settings.R

/** The name of each launcher text size (parity C7). */
@StringRes
internal fun FontSize.label(): Int = when (this) {
    FontSize.Small -> R.string.settings_font_size_small
    FontSize.Default -> R.string.settings_font_size_default
    FontSize.Large -> R.string.settings_font_size_large
    FontSize.Larger -> R.string.settings_font_size_larger
}
