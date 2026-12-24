package dev.sebesta.dastlauncher.core.ui.rail

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.core.model.RailSize

val RailSize.glyphScale: Float
    get() = when (this) {
        RailSize.Compact -> 0.85f
        RailSize.Default -> 1f
        RailSize.Large -> 1.3f
    }

val RailSize.extraTouchWidth: Dp
    get() = if (this == RailSize.Large) 16.dp else 0.dp

val RailSize.comfortablePitch: Dp
    get() = when (this) {
        RailSize.Compact -> 20.dp
        RailSize.Default -> 22.dp
        RailSize.Large -> 24.dp
    }
