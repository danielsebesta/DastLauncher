package dev.sebesta.dastlauncher.feature.home.data

import androidx.compose.runtime.Immutable
import dev.sebesta.dastlauncher.core.datastore.ActionButtonAction
import dev.sebesta.dastlauncher.core.datastore.HomeSettings
import dev.sebesta.dastlauncher.core.model.ThumbSide

/** The settings this feature reads (home and rail spec, section 4; design brief sections 1, 3 and 5). */
@Immutable
data class HomePreferences(
    val thumbSide: ThumbSide = ThumbSide.Right,
    val stripWidthDp: Int = DEFAULT_STRIP_WIDTH_DP,
    val maskWhileScrubbing: Boolean = true,
    val tickPerLetter: Boolean = true,
    val launchOnLift: Boolean = false,
    /** "Show alphabet on home": the rail's glyphs at rest. Off, the strip still answers touches. */
    val showAlphabetOnHome: Boolean = false,
    /** The black dim over the wallpaper behind home, in percent. */
    val homeDimPercent: Int = HomeSettings.DEFAULT_DIM_PERCENT,
    val actionButtonTap: ActionButtonAction = ActionButtonAction.Search,
    val actionButtonSwipeUp: ActionButtonAction = ActionButtonAction.Camera,
    val showRail: Boolean = true,
    val showFavouriteLabels: Boolean = true,
    val wallpaperDimPercent: Int = 0,
) {
    /** The width the rail takes from the column; none while the rail is hidden. */
    val railWidthDp: Int get() = if (showRail) stripWidthDp else 0

    companion object {
        const val DEFAULT_STRIP_WIDTH_DP = 48
    }
}
