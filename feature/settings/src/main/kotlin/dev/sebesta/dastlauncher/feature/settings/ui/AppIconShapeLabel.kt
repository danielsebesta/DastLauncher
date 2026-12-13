package dev.sebesta.dastlauncher.feature.settings.ui

import androidx.annotation.StringRes
import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.feature.settings.R

/** The name of each icon shape choice, which its row and the picker show. */
@StringRes
internal fun AppIconShape.label(): Int = when (this) {
    AppIconShape.System -> R.string.settings_icon_shape_system
    AppIconShape.Circle -> R.string.settings_icon_shape_circle
    AppIconShape.Squircle -> R.string.settings_icon_shape_squircle
    AppIconShape.RoundedSquare -> R.string.settings_icon_shape_rounded_square
    AppIconShape.Square -> R.string.settings_icon_shape_square
    AppIconShape.Teardrop -> R.string.settings_icon_shape_teardrop
    AppIconShape.Cookie4 -> R.string.settings_icon_shape_cookie4
    AppIconShape.Cookie7 -> R.string.settings_icon_shape_cookie7
    AppIconShape.Clover4 -> R.string.settings_icon_shape_clover4
    AppIconShape.Arch -> R.string.settings_icon_shape_arch
    AppIconShape.SoftBurst -> R.string.settings_icon_shape_soft_burst
    AppIconShape.Pebble -> R.string.settings_icon_shape_pebble
}
