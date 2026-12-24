package dev.sebesta.dastlauncher.core.ui.rail

import androidx.compose.runtime.Immutable
import dev.sebesta.dastlauncher.core.model.RailSize
import dev.sebesta.dastlauncher.core.model.ThumbSide

@Immutable
data class RailSetup(
    val thumbSide: ThumbSide = ThumbSide.Right,
    val ticks: Boolean = true,
    val followsFinger: Boolean = false,
    val size: RailSize = RailSize.Default,
)
