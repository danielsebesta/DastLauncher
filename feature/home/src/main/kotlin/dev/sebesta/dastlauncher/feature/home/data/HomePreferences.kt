package dev.sebesta.dastlauncher.feature.home.data

import androidx.compose.runtime.Immutable
import dev.sebesta.dastlauncher.core.datastore.HomeSettings
import dev.sebesta.dastlauncher.core.datastore.LauncherSettingsStore
import dev.sebesta.dastlauncher.core.model.RailLook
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
    val railLook: RailLook = RailLook(),
    val showFavouriteLabels: Boolean = true,
    val showSuggestions: Boolean = true,
    val sortWithinSectionByUsage: Boolean = false,
    val blockOffsetDp: Int = LauncherSettingsStore.DEFAULT_HOME_BLOCK_OFFSET_DP,
    val statusBarVisible: Boolean = true,
    val privateSpaceHideWhenLocked: Boolean = false,
) {
    val touchWidthDp: Int get() = stripWidthDp + railLook.extraTouchWidth.value.toInt()

    val railWidthDp: Int get() = if (showRail) touchWidthDp else 0

    companion object {
        const val DEFAULT_STRIP_WIDTH_DP = 48
    }
}
