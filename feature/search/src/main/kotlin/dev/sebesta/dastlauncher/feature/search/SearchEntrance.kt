package dev.sebesta.dastlauncher.feature.search

import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.util.lerp
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes

internal fun Modifier.searchEntrance(progress: () -> Float): Modifier = graphicsLayer {
    val opened = progress()
    val scale = lerp(ENTRANCE_SCALE_FROM, 1f, opened)
    compositingStrategy = CompositingStrategy.ModulateAlpha
    alpha = opened.coerceIn(0f, 1f)
    scaleX = scale
    scaleY = scale
    translationY = Sizes.SearchRevealRise.toPx() * (1f - opened)
}

private const val ENTRANCE_SCALE_FROM = 0.96f
