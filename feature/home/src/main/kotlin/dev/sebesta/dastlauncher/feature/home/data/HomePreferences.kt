package dev.sebesta.dastlauncher.feature.home.data

import androidx.compose.runtime.Immutable

/** The settings this feature reads (home and rail spec, section 4). */
@Immutable
data class HomePreferences(
    val thumbSide: ThumbSide = ThumbSide.Right,
    val stripWidthDp: Int = DEFAULT_STRIP_WIDTH_DP,
    val maskWhileScrubbing: Boolean = true,
    val tickPerLetter: Boolean = true,
    val launchOnLift: Boolean = false,
) {
    companion object {
        const val DEFAULT_STRIP_WIDTH_DP = 48
    }
}
