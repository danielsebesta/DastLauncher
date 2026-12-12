package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer

/**
 * Fades what scrolls past the column's top line out over the top [fadeHeight] pixels of the column, instead of cutting
 * it off hard (spec rule 7). The column starts that far above the top line, so a row that sits on the line is not
 * touched.
 */
internal fun Modifier.fadeUnderTopLine(fadeHeight: Float): Modifier =
    graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
        .drawWithContent {
            drawContent()
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.Transparent, Color.Black),
                    startY = 0f,
                    endY = fadeHeight,
                ),
                size = Size(size.width, fadeHeight),
                blendMode = BlendMode.DstIn,
            )
        }
