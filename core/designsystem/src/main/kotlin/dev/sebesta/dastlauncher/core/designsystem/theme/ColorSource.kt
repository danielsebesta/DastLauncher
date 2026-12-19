package dev.sebesta.dastlauncher.core.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

@Immutable
sealed interface ColorSource {
    data object Wallpaper : ColorSource

    data class Seed(val color: Color) : ColorSource
}

fun colorFromArgb(argb: Int): Color = Color(argb)
