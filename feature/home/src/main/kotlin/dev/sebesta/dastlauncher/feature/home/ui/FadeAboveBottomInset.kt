package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer

/**
 * Keeps rows from running under the navigation bar or the gesture bar: what scrolls toward the bottom [inset] fades out
 * over [fadeHeight] pixels, and nothing is drawn inside the inset itself. The column is laid out to the window's
 * bottom edge, so a row that has not scrolled is untouched: the last row rests above the inset (spare space after it
 * comes from the content padding). With a [fadeHeight] of 0 the column is cut off at the inset instead.
 */
internal fun Modifier.fadeAboveBottomInset(inset: Float, fadeHeight: Float): Modifier =
    graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
        .drawWithContent {
            drawContent()
            val edge = size.height - inset
            if (fadeHeight > 0f) {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color.Black, Color.Transparent),
                        startY = edge - fadeHeight,
                        endY = edge,
                    ),
                    topLeft = Offset(0f, edge - fadeHeight),
                    size = Size(size.width, fadeHeight),
                    blendMode = BlendMode.DstIn,
                )
            }
            drawRect(
                color = Color.Transparent,
                topLeft = Offset(0f, edge),
                size = Size(size.width, inset),
                blendMode = BlendMode.DstIn,
            )
        }
