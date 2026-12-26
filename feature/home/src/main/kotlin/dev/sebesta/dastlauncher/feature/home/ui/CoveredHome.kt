package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import dev.sebesta.dastlauncher.core.designsystem.motion.HomeMotionDefaults

internal fun Modifier.leavesUnder(cover: () -> Float): Modifier = graphicsLayer {
    val progress = cover()
    val scale = searchHomeScale(progress, HomeMotionDefaults.SEARCH_HOME_SCALE)
    compositingStrategy = CompositingStrategy.ModulateAlpha
    alpha = searchHomeAlpha(progress, HomeMotionDefaults.SEARCH_HOME_ALPHA)
    translationY = searchHomeTranslationPx(progress, HomeMotionDefaults.SearchHomeLift.toPx())
    scaleX = scale
    scaleY = scale
}
