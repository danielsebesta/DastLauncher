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
