package dev.sebesta.dastlauncher.feature.home.data

import androidx.compose.runtime.Immutable
import dev.sebesta.dastlauncher.core.datastore.HomeSettings
import dev.sebesta.dastlauncher.core.model.RailSize
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.core.ui.rail.extraTouchWidth
import dev.sebesta.dastlauncher.data.settings.DastButtonSettings

@Immutable
data class HomePreferences(
    val thumbSide: ThumbSide = ThumbSide.Right,
    val stripWidthDp: Int = DEFAULT_STRIP_WIDTH_DP,
    val maskWhileScrubbing: Boolean = true,
    val tickPerLetter: Boolean = true,
    val launchOnLift: Boolean = false,
    val showAlphabetOnHome: Boolean = true,
    val homeDimPercent: Int = HomeSettings.DEFAULT_DIM_PERCENT,
    val dastButton: DastButtonSettings = DastButtonSettings(),
    val showRail: Boolean = true,
    val railFollowsFinger: Boolean = false,
    val railSize: RailSize = RailSize.Default,
    val showFavouriteLabels: Boolean = true,
    val showSuggestions: Boolean = true,
    val sortWithinSectionByUsage: Boolean = false,
    val blockOffsetDp: Int = 0,
    val statusBarVisible: Boolean = true,
    val privateSpaceHideWhenLocked: Boolean = false,
) {
    val railWidthDp: Int get() = if (showRail) stripWidthDp + railSize.extraTouchWidth.value.toInt() else 0

    companion object {
        const val DEFAULT_STRIP_WIDTH_DP = 48
    }
}
