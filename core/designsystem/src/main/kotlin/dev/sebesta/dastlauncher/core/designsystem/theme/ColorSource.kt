package dev.sebesta.dastlauncher.core.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/** Where the accent colours of the theme come from. */
@Immutable
sealed interface ColorSource {
    /**
     * The platform's dynamic colour on API 31 and later. Below that, a scheme generated from the wallpaper's
     * primary colour, or from [DefaultSeedColor] when the wallpaper reports none.
     */
    data object Wallpaper : ColorSource

    /** A scheme generated from one colour: a preset or a colour the user picked. */
    data class Seed(val color: Color) : ColorSource
}

/** The colour a user picked, stored as one ARGB [Int], as a seed for [ColorSource.Seed]. */
fun colorFromArgb(argb: Int): Color = Color(argb)
