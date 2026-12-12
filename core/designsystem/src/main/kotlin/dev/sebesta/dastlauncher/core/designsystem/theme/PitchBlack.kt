package dev.sebesta.dastlauncher.core.designsystem.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color

/**
 * Turns the lowest surfaces of a dark scheme black for OLED screens: the backgrounds of search, settings and the A to Z
 * scrim (design brief, section 11). The containers that sit above them keep their tone and the dynamic tint, so
 * sheets, cards and controls still stand apart from the background.
 */
internal fun ColorScheme.toPitchBlack(): ColorScheme = copy(
    background = Color.Black,
    surface = Color.Black,
    surfaceDim = Color.Black,
    surfaceContainerLowest = Color.Black,
    surfaceContainerLow = Color.Black,
)
