package dev.sebesta.dastlauncher.core.designsystem.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color

/**
 * Turns the lowest surfaces of a dark scheme black for OLED screens. The containers that sit above them keep their
 * tone, so sheets, search and popups still stand apart from the background.
 */
internal fun ColorScheme.toPitchBlack(): ColorScheme = copy(
    background = Color.Black,
    surface = Color.Black,
    surfaceDim = Color.Black,
    surfaceContainerLowest = Color.Black,
)
