package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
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
private const val GEAR_TEETH = 8
private const val GEAR_TOOTH_OUT = 1f
private const val GEAR_TOOTH_IN = 0.8f
private const val GEAR_HOLE = 0.3f

/** The favourites glyph: a star, outlined at rest and filled while selected, so selection is not colour alone. */
internal fun DrawScope.drawStarGlyph(
    center: Offset,
    size: Float,
    color: Color,
    alpha: Float,
    filled: Boolean,
    path: Path = Path(),
) {
    val outer = size / 2f
    val inner = outer * STAR_INNER_SHARE
    path.reset()
    repeat(STAR_POINTS * 2) { step ->
        val radius = if (step % 2 == 0) outer else inner
        val angle = -PI / 2 + step * PI / STAR_POINTS
        val pointX = center.x + radius * cos(angle).toFloat()
        val pointY = center.y + radius * sin(angle).toFloat()
        if (step == 0) path.moveTo(pointX, pointY) else path.lineTo(pointX, pointY)
    }
    path.close()
    drawPath(path, color, alpha, glyphStyle(size, filled))
}

/** The "#" glyph: a small circle, outlined at rest and filled while selected. */
internal fun DrawScope.drawCircleGlyph(center: Offset, radius: Float, color: Color, alpha: Float, filled: Boolean) {
    drawCircle(color, radius, center, alpha, glyphStyle(radius * 2f, filled))
}

/**
 * The Settings glyph: a gear drawn as a path, not U+2699, so it stays non-tofu at every font scale and mirrors with
 * the rail on the Left thumb side (home and rail spec rule 18).
 */
internal fun DrawScope.drawGearGlyph(
    center: Offset,
    size: Float,
    color: Color,
    alpha: Float,
    filled: Boolean,
    path: Path = Path(),
) {
    val outer = size / 2f
    val tooth = outer * GEAR_TOOTH_OUT
    val valley = outer * GEAR_TOOTH_IN
    val hole = outer * GEAR_HOLE
    path.reset()
    path.fillType = PathFillType.EvenOdd
    // Rounded teeth: each tooth tip and valley is a quadratic curve through the midpoint between
    // neighbouring points, so the gear reads soft like the rounded symbols instead of a sharp star.
    val points = List(GEAR_TEETH * 2) { step ->
        val radius = if (step % 2 == 0) tooth else valley
        val angle = -PI / 2 + step * PI / GEAR_TEETH
        Offset(center.x + radius * cos(angle).toFloat(), center.y + radius * sin(angle).toFloat())
    }
    points.forEachIndexed { step, point ->
        val next = points[(step + 1) % points.size]
        val mid = Offset((point.x + next.x) / 2f, (point.y + next.y) / 2f)
        if (step == 0) path.moveTo(mid.x, mid.y)
        path.quadraticBezierTo(point.x, point.y, mid.x, mid.y)
    }
    path.close()
    path.addOval(Rect(center.x - hole, center.y - hole, center.x + hole, center.y + hole))
    drawPath(path, color, alpha, glyphStyle(size, filled))
}

private fun glyphStyle(size: Float, filled: Boolean): DrawStyle = if (filled) Fill else Stroke(size * OUTLINE_SHARE)

/** The filled star shown in the letter bubble while the favourites entry is selected. */
@Composable
internal fun StarGlyph(color: Color, modifier: Modifier = Modifier) {
    val path = remember { Path() }
    Canvas(modifier.size(HomeTokens.BubbleGlyphSize)) {
        drawStarGlyph(
            Offset(size.width / 2f, size.height / 2f),
            size.width,
            color,
            alpha = 1f,
            filled = true,
            path = path,
        )
    }
}

/** The filled gear shown in the letter bubble while the Settings entry is selected. */
@Composable
internal fun GearGlyph(color: Color, modifier: Modifier = Modifier) {
    val path = remember { Path() }
    Canvas(modifier.size(HomeTokens.BubbleGlyphSize)) {
        drawGearGlyph(
            Offset(size.width / 2f, size.height / 2f),
            size.width,
            color,
            alpha = 1f,
            filled = true,
            path = path,
        )
    }
}

@Preview
@Composable
private fun StarGlyphPreview() {
    DastLauncherTheme { StarGlyph(MaterialTheme.colorScheme.onSurface) }
}

@Preview
@Composable
private fun GearGlyphPreview() {
    DastLauncherTheme { GearGlyph(MaterialTheme.colorScheme.onSurface) }
}
