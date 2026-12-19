package dev.sebesta.dastlauncher.feature.settings.ui

import androidx.annotation.StringRes
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.feature.settings.R

@StringRes
internal fun ThumbSide.label(): Int = when (this) {
    ThumbSide.Left -> R.string.settings_thumb_side_left
    ThumbSide.Right -> R.string.settings_thumb_side_right
}
