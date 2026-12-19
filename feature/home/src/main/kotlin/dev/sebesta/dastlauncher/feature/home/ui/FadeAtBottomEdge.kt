package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer

/**
 * The column runs to the window's bottom edge, under the navigation bar and the Dast Button, so no empty band cuts it
 * off; what scrolls toward that edge fades out over [fadeHeight] pixels while [fadeWhile] holds. Room to lift the last
 * row above the button and the bar comes from the list's content padding. With a [fadeHeight] of 0 nothing is drawn
 * over the content.
 *
 * [fadeWhile] is read while drawing, so it changing does not recompose anything, and the gradient is made once per
 * size rather than on every frame of a scroll.
 */
internal fun Modifier.fadeAtBottomEdge(fadeHeight: Float, fadeWhile: () -> Boolean = { true }): Modifier =
    graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
        .drawWithCache {
            val top = size.height - fadeHeight
            val fade = Brush.verticalGradient(
                colors = listOf(Color.Black, Color.Transparent),
                startY = top,
                endY = size.height,
            )
            onDrawWithContent {
                drawContent()
                if (fadeHeight > 0f && fadeWhile()) {
                    drawRect(
                        brush = fade,
                        topLeft = Offset(0f, top),
                        size = Size(size.width, fadeHeight),
                        blendMode = BlendMode.DstIn,
                    )
                }
            }
        }
