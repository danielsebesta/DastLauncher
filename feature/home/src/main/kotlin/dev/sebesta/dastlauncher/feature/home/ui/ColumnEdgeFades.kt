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

internal fun Modifier.columnEdgeFades(topHeight: Float, bottomHeight: Float, fadeBottom: () -> Boolean): Modifier {
    if (topHeight <= 0f && bottomHeight <= 0f) return this
    return graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
        .drawWithCache {
            val bottomStart = size.height - bottomHeight
            val topFade = Brush.verticalGradient(
                colors = listOf(Color.Transparent, Color.Black),
                startY = 0f,
                endY = topHeight,
            )
            val bottomFade = Brush.verticalGradient(
                colors = listOf(Color.Black, Color.Transparent),
                startY = bottomStart,
                endY = size.height,
            )
            onDrawWithContent {
                drawContent()
                if (topHeight > 0f) {
                    drawRect(brush = topFade, size = Size(size.width, topHeight), blendMode = BlendMode.DstIn)
                }
                if (bottomHeight > 0f && fadeBottom()) {
                    drawRect(
                        brush = bottomFade,
                        topLeft = Offset(0f, bottomStart),
                        size = Size(size.width, bottomHeight),
                        blendMode = BlendMode.DstIn,
                    )
                }
            }
        }
}
