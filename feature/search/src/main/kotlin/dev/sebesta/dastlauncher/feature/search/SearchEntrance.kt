package dev.sebesta.dastlauncher.feature.search

import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import dev.sebesta.dastlauncher.core.designsystem.motion.HomeMotionDefaults

internal fun Modifier.searchEntrance(progress: () -> Float): Modifier = graphicsLayer {
    val shown = progress().coerceIn(0f, 1f)
    compositingStrategy = CompositingStrategy.ModulateAlpha
    alpha = HomeMotionDefaults.SEARCH_ENTER_ALPHA_FROM + (1f - HomeMotionDefaults.SEARCH_ENTER_ALPHA_FROM) * shown
    translationY = HomeMotionDefaults.SearchEnterOffset.toPx() * (1f - shown)
}
