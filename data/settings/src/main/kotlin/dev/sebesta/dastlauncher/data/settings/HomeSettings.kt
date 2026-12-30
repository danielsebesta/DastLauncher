package dev.sebesta.dastlauncher.data.settings

import dev.sebesta.dastlauncher.core.datastore.LauncherSettingsStore
import dev.sebesta.dastlauncher.core.model.RailLook
import dev.sebesta.dastlauncher.core.model.ThumbSide

data class HomeSettings(
    val thumbSide: ThumbSide = ThumbSide.Right,
    val showFavouriteLabels: Boolean = true,
    val showRail: Boolean = true,
    val railLook: RailLook = RailLook(),
    val showRailLettersOnHome: Boolean = true,
    val tickPerLetter: Boolean = true,
    val showSuggestions: Boolean = true,
    val sortWithinSectionByUsage: Boolean = false,
    val blockOffsetDp: Int = LauncherSettingsStore.DEFAULT_HOME_BLOCK_OFFSET_DP,
    val hideStatusBar: Boolean = false,
    val rotation: HomeRotation = HomeRotation.FollowSystem,
    val dastButton: DastButtonSettings = DastButtonSettings(),
    val privateSpaceHideWhenLocked: Boolean = false,
)
