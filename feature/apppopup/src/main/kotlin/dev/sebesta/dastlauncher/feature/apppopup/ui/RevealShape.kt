package dev.sebesta.dastlauncher.feature.apppopup.ui

import androidx.compose.foundation.shape.CornerSize
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection

/**
 * The part of the card that is visible while it grows: [start] is the row, relative to the card's top-left corner,
 * and at [fraction] 1 it is the whole card.
 */
internal class RevealShape(
    private val start: Rect,
    private val fraction: Float,
    private val corner: CornerSize,
) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val visible = lerp(start, Rect(Offset.Zero, size), fraction.coerceAtLeast(0f))
        return Outline.Rounded(RoundRect(visible, CornerRadius(corner.toPx(visible.size, density))))
    }
}
