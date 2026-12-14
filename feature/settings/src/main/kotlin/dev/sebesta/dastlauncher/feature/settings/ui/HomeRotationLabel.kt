package dev.sebesta.dastlauncher.feature.settings.ui

import androidx.annotation.StringRes
import dev.sebesta.dastlauncher.data.settings.HomeRotation
import dev.sebesta.dastlauncher.feature.settings.R

/** The name of each rotation choice, which its row and the picker show. */
@StringRes
internal fun HomeRotation.label(): Int = when (this) {
    HomeRotation.FollowSystem -> R.string.settings_rotation_follow_system
    HomeRotation.PortraitOnly -> R.string.settings_rotation_portrait_only
}
