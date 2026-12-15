package dev.sebesta.dastlauncher.data.settings

import dev.sebesta.dastlauncher.core.model.ThumbSide

/**
 * What the home screen reads (settings spec rules 37 and 39, home and rail spec rules 5 and 30).
 *
 * @param showFavouriteLabels the favourite rows draw their name. Their icon is always drawn, so a row never ends up
 *   with neither (settings spec rule 37).
 * @param showRail the alphabet rail is drawn on home.
 * @param tickPerLetter the rail ticks on every change of letter, when the system's touch feedback allows it.
 * @param showSuggestions the most-used apps fill the end of the favourites block (parity H5). On by default.
 * @param sortWithinSectionByUsage apps inside each letter order by launch usage instead of alphabetically
 *   (parity L6). Off by default, so alphabetical order is unchanged.
 * @param blockOffsetDp how far the clock and favourites were moved from their default place, positive down.
 * @param hideStatusBar home draws without the system status bar; a swipe from the top edge reveals it
 *   transiently (parity C10). Off by default.
 * @param rotation whether home may rotate with the device or stays portrait (parity T6). Follows the system
 *   by default, which is what an unset orientation already did.
 * @param dastButton the one button in home's bottom corner: whether it shows and what it runs (parity L7, X5).
 * @param privateSpaceHideWhenLocked Android 15's own "hide private space when locked" (app index spec rule 54),
 *   off by default and ignored on Android 16+, where the system's flag wins. A plain launcher-behaviour
 *   boolean: it says how home draws the locked space, never anything about the space itself, and a backup
 *   never carries it because exporting it would reveal that a space exists.
 */
data class HomeSettings(
    val thumbSide: ThumbSide = ThumbSide.Right,
    val showFavouriteLabels: Boolean = true,
    val showRail: Boolean = true,
    val tickPerLetter: Boolean = true,
    val showSuggestions: Boolean = true,
    val sortWithinSectionByUsage: Boolean = false,
    val blockOffsetDp: Int = 0,
    val hideStatusBar: Boolean = false,
    val rotation: HomeRotation = HomeRotation.FollowSystem,
    val dastButton: DastButtonSettings = DastButtonSettings(),
    val privateSpaceHideWhenLocked: Boolean = false,
)
