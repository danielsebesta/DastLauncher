package dev.sebesta.dastlauncher.core.designsystem.illustration

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector

internal class IllustrationScope(
    private val canvas: DrawScope,
    val colors: IllustrationColors,
    private val icons: Map<ImageVector, Painter>,
) {
    fun circle(x: Float, y: Float, radius: Float, color: Color) = canvas.drawCircle(color, radius, Offset(x, y))

    fun box(bounds: Rect, corner: Float, color: Color) =
        canvas.drawRoundRect(color, bounds.topLeft, bounds.size, CornerRadius(corner))

    fun frame(bounds: Rect, corner: Float, width: Float, color: Color) {
        val inner = bounds.deflate(width / 2f)
        canvas.drawRoundRect(
            color,
            inner.topLeft,
            inner.size,
            CornerRadius(corner - width / 2f),
            style = Stroke(width),
        )
    }

    fun fill(color: Color, shape: Path.() -> Unit) = canvas.drawPath(Path().apply(shape), color)

    fun icon(icon: ImageVector, x: Float, y: Float, size: Float, color: Color) {
        canvas.translate(x - size / 2f, y - size / 2f) {
            with(icons.getValue(icon)) { draw(Size(size, size), colorFilter = ColorFilter.tint(color)) }
        }
    }

    fun turned(degrees: Float, pivot: Offset, draw: IllustrationScope.() -> Unit) =
        canvas.rotate(degrees, pivot) { IllustrationScope(this, colors, icons).draw() }
}
