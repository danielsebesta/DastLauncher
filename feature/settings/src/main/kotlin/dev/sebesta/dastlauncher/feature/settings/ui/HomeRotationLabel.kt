package dev.sebesta.dastlauncher.feature.settings.ui

import androidx.annotation.StringRes
import dev.sebesta.dastlauncher.data.settings.HomeRotation
import dev.sebesta.dastlauncher.feature.settings.R

@StringRes
internal fun HomeRotation.label(): Int = when (this) {
    HomeRotation.FollowSystem -> R.string.settings_rotation_follow_system
    HomeRotation.PortraitOnly -> R.string.settings_rotation_portrait_only
}
