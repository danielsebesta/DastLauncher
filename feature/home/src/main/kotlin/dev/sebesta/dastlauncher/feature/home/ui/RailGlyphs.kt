package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.DrawStyle
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private const val STAR_POINTS = 5
private const val STAR_INNER_SHARE = 0.42f
private const val OUTLINE_SHARE = 0.11f

/** The favourites glyph: a star, outlined at rest and filled while selected, so selection is not colour alone. */
internal fun DrawScope.drawStarGlyph(center: Offset, size: Float, color: Color, alpha: Float, filled: Boolean) {
    val outer = size / 2f
    val inner = outer * STAR_INNER_SHARE
    val path = Path()
    repeat(STAR_POINTS * 2) { step ->
        val radius = if (step % 2 == 0) outer else inner
        val angle = -PI / 2 + step * PI / STAR_POINTS
        val point = Offset(center.x + radius * cos(angle).toFloat(), center.y + radius * sin(angle).toFloat())
        if (step == 0) path.moveTo(point.x, point.y) else path.lineTo(point.x, point.y)
    }
    path.close()
    drawPath(path, color, alpha, glyphStyle(size, filled))
}

/** The "#" glyph: a small circle, outlined at rest and filled while selected. */
internal fun DrawScope.drawCircleGlyph(center: Offset, radius: Float, color: Color, alpha: Float, filled: Boolean) {
    drawCircle(color, radius, center, alpha, glyphStyle(radius * 2f, filled))
}

private fun glyphStyle(size: Float, filled: Boolean): DrawStyle = if (filled) Fill else Stroke(size * OUTLINE_SHARE)
