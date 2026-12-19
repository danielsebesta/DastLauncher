package dev.sebesta.dastlauncher.core.designsystem.theme

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class ListDensity(val key: String, val rowMinHeight: Dp, val iconSize: Dp) {
    Compact("compact", rowMinHeight = Sizes.MinTouchTarget, iconSize = Sizes.AppIconSmall),
    Normal("normal", rowMinHeight = Sizes.HomeRowMinHeight, iconSize = Sizes.HomeRowIcon),
    Large("large", rowMinHeight = 64.dp, iconSize = Sizes.AppIconLarge),
    ;

    companion object {
        fun fromKey(key: String?): ListDensity = entries.firstOrNull { it.key == key } ?: Normal
    }
}
