package dev.sebesta.dastlauncher.feature.settings

import androidx.compose.runtime.Immutable
import dev.sebesta.dastlauncher.data.settings.ThemePreset

/**
 * A theme preset the Themes page just applied, until its reveal has played or been skipped (parity C14).
 * [sequence] tells two applies of the same preset apart so each one announces and replays.
 */
@Immutable
data class ThemeRevealRequest(
    val preset: ThemePreset,
    val sequence: Int,
)
