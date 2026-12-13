package dev.sebesta.dastlauncher.data.settings

import dev.sebesta.dastlauncher.core.model.ThumbSide

/**
 * What the home screen reads (settings spec rules 37 and 39, home and rail spec rules 5 and 30).
 *
 * @param showFavouriteLabels the favourite rows draw their name. Their icon is always drawn, so a row never ends up
 *   with neither (settings spec rule 37).
 * @param showRail the alphabet rail is drawn on home.
 * @param tickPerLetter the rail ticks on every change of letter, when the system's touch feedback allows it.
 */
data class HomeSettings(
    val thumbSide: ThumbSide = ThumbSide.Right,
    val showFavouriteLabels: Boolean = true,
    val showRail: Boolean = true,
    val tickPerLetter: Boolean = true,
)
