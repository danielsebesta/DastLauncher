package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.systemGestures
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import dev.sebesta.dastlauncher.core.model.ThumbSide

@Composable
internal fun backStartsAt(thumbSide: ThumbSide): Boolean {
    val density = LocalDensity.current
    val direction = LocalLayoutDirection.current
    val gestures = WindowInsets.systemGestures
    val width = when (thumbSide) {
        ThumbSide.Left -> gestures.getLeft(density, direction)
        ThumbSide.Right -> gestures.getRight(density, direction)
    }
    return width > 0
}
