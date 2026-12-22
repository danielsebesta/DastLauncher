package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer

internal fun Modifier.fadesWith(alpha: () -> Float): Modifier = graphicsLayer {
    compositingStrategy = CompositingStrategy.ModulateAlpha
    this.alpha = alpha()
}
