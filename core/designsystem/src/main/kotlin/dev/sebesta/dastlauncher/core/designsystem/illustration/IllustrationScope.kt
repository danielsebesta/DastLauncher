package dev.sebesta.dastlauncher.core.designsystem.illustration

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate

internal class IllustrationScope(
    private val canvas: DrawScope,
    val colors: IllustrationColors,
) {
    fun circle(x: Float, y: Float, radius: Float, color: Color) = canvas.drawCircle(color, radius, Offset(x, y))

    fun box(bounds: Rect, corner: Float, color: Color) =
        canvas.drawRoundRect(color, bounds.topLeft, bounds.size, CornerRadius(corner))

    fun fill(color: Color, shape: Path.() -> Unit) = canvas.drawPath(Path().apply(shape), color)

    fun stroke(color: Color, width: Float, shape: Path.() -> Unit) {
        canvas.drawPath(
            Path().apply(shape),
            color,
            style = Stroke(width, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
    }

    fun turned(degrees: Float, pivot: Offset, draw: IllustrationScope.() -> Unit) =
        canvas.rotate(degrees, pivot) { IllustrationScope(this, colors).draw() }
}
