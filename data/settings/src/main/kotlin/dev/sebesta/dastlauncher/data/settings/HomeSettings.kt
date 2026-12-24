package dev.sebesta.dastlauncher.data.settings

import dev.sebesta.dastlauncher.core.model.RailSize
import dev.sebesta.dastlauncher.core.model.ThumbSide

data class HomeSettings(
    val thumbSide: ThumbSide = ThumbSide.Right,
    val showFavouriteLabels: Boolean = true,
    val showRail: Boolean = true,
    val railFollowsFinger: Boolean = false,
    val railSize: RailSize = RailSize.Default,
    val showRailLettersOnHome: Boolean = true,
    val tickPerLetter: Boolean = true,
    val showSuggestions: Boolean = true,
    val sortWithinSectionByUsage: Boolean = false,
    val blockOffsetDp: Int = 0,
    val hideStatusBar: Boolean = false,
    val rotation: HomeRotation = HomeRotation.FollowSystem,
    val dastButton: DastButtonSettings = DastButtonSettings(),
    val privateSpaceHideWhenLocked: Boolean = false,
)
