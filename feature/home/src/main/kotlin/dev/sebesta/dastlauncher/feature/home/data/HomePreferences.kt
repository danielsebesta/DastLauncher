package dev.sebesta.dastlauncher.feature.home.data

import androidx.compose.runtime.Immutable
import dev.sebesta.dastlauncher.core.datastore.HomeSettings
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.data.settings.DastButtonSettings

/** The settings this feature reads (home and rail spec, section 4; design brief sections 1, 3 and 5). */
@Immutable
data class HomePreferences(
    val thumbSide: ThumbSide = ThumbSide.Right,
    val stripWidthDp: Int = DEFAULT_STRIP_WIDTH_DP,
    val maskWhileScrubbing: Boolean = true,
    val tickPerLetter: Boolean = true,
    val launchOnLift: Boolean = false,
    /** "Show alphabet on home": the rail's glyphs at rest (default on, maintainer decision 2026-12-13). Off, the
     * strip still answers touches and the glyphs appear with the list. */
    val showAlphabetOnHome: Boolean = true,
    /** The black dim over the wallpaper behind home, in percent. */
    val homeDimPercent: Int = HomeSettings.DEFAULT_DIM_PERCENT,
    /** The Dast Button as stored: shown or not, and its tap and swipe-up actions (parity L7, X5). */
    val dastButton: DastButtonSettings = DastButtonSettings(),
    val showRail: Boolean = true,
    val showFavouriteLabels: Boolean = true,
    /** The suggested most-used apps at the end of the favourites block (parity H5). */
    val showSuggestions: Boolean = true,
    /** Apps inside each letter ordered by launch usage instead of alphabetically (parity L6). */
    val sortWithinSectionByUsage: Boolean = false,
    /** How far the clock and favourites were moved from their default place, positive down. */
    val blockOffsetDp: Int = 0,
    /** The system status bar is shown; home draws its top scrim only then (parity C10). */
    val statusBarVisible: Boolean = true,
    /**
     * Android 15's own "hide private space when locked" (app index spec rule 54), off by default and ignored on
     * Android 16+, where the system's flag wins.
     */
    val privateSpaceHideWhenLocked: Boolean = false,
    /**
     * Themed icons and derived glyphs, as the appearance settings hold them. A shortcut row's icon
     * is asked for again when either changes, the same way an app row's is; without them here the
     * row would keep the picture it first loaded until it left the screen.
     */
    val themedIcons: Boolean = false,
    val deriveGlyph: Boolean = false,
) {
    /** The width the rail takes from the column; none while the rail is hidden. */
    val railWidthDp: Int get() = if (showRail) stripWidthDp else 0

    companion object {
        const val DEFAULT_STRIP_WIDTH_DP = 48
    }
}
