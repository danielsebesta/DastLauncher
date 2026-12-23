package dev.sebesta.dastlauncher.feature.apppopup.ui

import androidx.compose.foundation.ScrollState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection

internal fun Modifier.scrollEndFade(scroll: ScrollState, width: Dp): Modifier =
    graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
        .drawWithContent {
            drawContent()
            if (scroll.canScrollForward) {
                val fade = width.toPx()
                val toEnd = layoutDirection == LayoutDirection.Ltr
                val left = if (toEnd) size.width - fade else 0f
                val colours = listOf(Color.Black, Color.Transparent)
                drawRect(
                    brush = Brush.horizontalGradient(if (toEnd) colours else colours.reversed(), left, left + fade),
                    topLeft = Offset(left, 0f),
                    size = Size(fade, size.height),
                    blendMode = BlendMode.DstIn,
                )
            }
        }
