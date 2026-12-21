package dev.sebesta.dastlauncher.feature.mediacard

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import kotlin.math.hypot

internal data class CoverRevealShape(
    private val progress: Float,
    private val direction: TrackChangeDirection,
) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline =
        Outline.Generic(Path().apply { addOval(revealBounds(size)) })

    fun revealBounds(size: Size): Rect {
        val startX = if (direction == TrackChangeDirection.Next) 0f else size.width
        val farthest = hypot(size.width, size.height / 2)
        return Rect(center = Offset(startX, size.height / 2), radius = farthest * progress.coerceAtLeast(0f))
    }
}
