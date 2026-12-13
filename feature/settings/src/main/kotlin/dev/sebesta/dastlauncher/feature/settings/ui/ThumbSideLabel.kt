package dev.sebesta.dastlauncher.feature.settings.ui

import androidx.annotation.StringRes
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.feature.settings.R

/** The name of each side, which its row and the picker show. The side is physical, never mirrored. */
@StringRes
internal fun ThumbSide.label(): Int = when (this) {
    ThumbSide.Left -> R.string.settings_thumb_side_left
    ThumbSide.Right -> R.string.settings_thumb_side_right
}
