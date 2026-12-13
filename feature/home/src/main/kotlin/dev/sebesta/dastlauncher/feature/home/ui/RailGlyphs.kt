package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.DrawStyle
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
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

/** The filled star shown in the letter bubble while the favourites entry is selected. */
@Composable
internal fun StarGlyph(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier.size(HomeTokens.BubbleGlyphSize)) {
        drawStarGlyph(Offset(size.width / 2f, size.height / 2f), size.width, color, alpha = 1f, filled = true)
    }
}

@Preview
@Composable
private fun StarGlyphPreview() {
    DastLauncherTheme { StarGlyph(MaterialTheme.colorScheme.onSurface) }
}
