package dev.sebesta.dastlauncher.feature.settings

import androidx.compose.runtime.Immutable
import dev.sebesta.dastlauncher.data.settings.ThemePreset

@Immutable
data class ThemeRevealRequest(
    val preset: ThemePreset,
    val sequence: Int,
)
