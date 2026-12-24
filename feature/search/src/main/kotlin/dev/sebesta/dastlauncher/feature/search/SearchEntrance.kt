package dev.sebesta.dastlauncher.feature.search

import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.util.lerp
import dev.sebesta.dastlauncher.core.designsystem.motion.FadeThrough
import dev.sebesta.dastlauncher.core.designsystem.motion.SPATIAL_HIDDEN_SCALE
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes

internal fun Modifier.searchEntrance(progress: () -> Float): Modifier = graphicsLayer {
    val opened = progress()
    val scale = lerp(SPATIAL_HIDDEN_SCALE, 1f, opened)
    compositingStrategy = CompositingStrategy.ModulateAlpha
    alpha = FadeThrough.arriving(opened)
    scaleX = scale
    scaleY = scale
    translationY = Sizes.SearchRevealRise.toPx() * (1f - opened)
}
