package dev.sebesta.dastlauncher.feature.apppopup.ui

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection

internal fun Modifier.scrollFade(scroll: ScrollState, length: Dp, orientation: Orientation): Modifier =
    graphicsLayer {
        val fades = scroll.canScrollForward || scroll.canScrollBackward
        compositingStrategy = if (fades) CompositingStrategy.Offscreen else CompositingStrategy.Auto
    }.drawWithContent {
        drawContent()
        if (scroll.canScrollForward) drawFade(length, orientation, towardsEnd = true)
        if (scroll.canScrollBackward) drawFade(length, orientation, towardsEnd = false)
    }

private fun DrawScope.drawFade(length: Dp, orientation: Orientation, towardsEnd: Boolean) {
    val fade = length.toPx()
    val vertical = orientation == Orientation.Vertical
    val atFarEdge = if (vertical || layoutDirection == LayoutDirection.Ltr) towardsEnd else !towardsEnd
    val extent = if (vertical) size.height else size.width
    val start = if (atFarEdge) extent - fade else 0f
    val colours = listOf(Color.Black, Color.Transparent).let { if (atFarEdge) it else it.reversed() }
    drawRect(
        brush = if (vertical) {
            Brush.verticalGradient(colours, startY = start, endY = start + fade)
        } else {
            Brush.horizontalGradient(colours, startX = start, endX = start + fade)
        },
        blendMode = BlendMode.DstIn,
    )
}
