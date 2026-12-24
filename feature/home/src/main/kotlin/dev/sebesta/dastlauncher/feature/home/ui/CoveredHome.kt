package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import dev.sebesta.dastlauncher.core.designsystem.motion.FadeThrough
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes

internal fun Modifier.leavesUnder(cover: () -> Float): Modifier = graphicsLayer {
    val progress = cover()
    val scale = 1f - HOME_SHRINK * progress
    compositingStrategy = CompositingStrategy.ModulateAlpha
    alpha = FadeThrough.leaving(progress)
    translationY = -Sizes.SearchRevealHomeLift.toPx() * progress
    scaleX = scale
    scaleY = scale
}

private const val HOME_SHRINK = 0.04f
