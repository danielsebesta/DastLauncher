package dev.sebesta.dastlauncher.feature.settings.ui

import androidx.annotation.StringRes
import dev.sebesta.dastlauncher.core.model.RailSize
import dev.sebesta.dastlauncher.feature.settings.R

@StringRes
internal fun RailSize.label(): Int = when (this) {
    RailSize.Compact -> R.string.settings_rail_size_compact
    RailSize.Default -> R.string.settings_rail_size_default
    RailSize.Large -> R.string.settings_rail_size_large
}
