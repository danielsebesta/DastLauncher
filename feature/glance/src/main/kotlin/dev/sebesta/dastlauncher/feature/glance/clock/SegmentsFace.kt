package dev.sebesta.dastlauncher.feature.glance.clock

import androidx.compose.foundation.Canvas
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.motion.ExpressiveMotion
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme

@Composable
internal fun SegmentsFace(parts: ClockParts, ink: ClockInk, size: ClockSize, modifier: Modifier = Modifier) {
    val text = parts.hours + ":" + parts.minutes.orEmpty()
    ExpressiveMotion {
        val transition = rememberClockTransition(
            text = text,
            reducedMotion = DastTheme.reducedMotion,
            effectsSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
        )
        val columns = SegmentGlyphs.widthOf(transition.text) * DotMatrixGlyphs.ROWS
        Canvas(modifier.dotGrid(columns, dotCellPx(size))) { drawSegments(transition, ink) }
    }
}

private fun DrawScope.drawSegments(transition: ClockTransition, ink: ClockInk) {
    val height = size.width / SegmentGlyphs.widthOf(transition.text)
    var left = 0f
    transition.text.forEachIndexed { index, char ->
        val origin = Offset(left, 0f)
        if (SegmentGlyphs.isDigit(char)) {
            val leaving = SegmentGlyphs.leavingChar(transition.text, transition.leaving, index)
            drawDigit(char, leaving ?: char, transition.progress.value, origin, height, ink)
        } else {
            drawColon(origin, height, ink)
        }
        left += (SegmentGlyphs.widthOf(char) + SegmentGlyphs.GAP) * height
    }
}

private fun DrawScope.drawDigit(
    char: Char,
    leaving: Char,
    progress: Float,
    origin: Offset,
    height: Float,
    ink: ClockInk,
) {
    Segment.entries.forEach { segment ->
        val lit = SegmentGlyphs.isLit(char, segment)
        val share = when {
            lit == SegmentGlyphs.isLit(leaving, segment) -> if (lit) 1f else 0f
            lit -> progress
            else -> 1f - progress
        }.coerceIn(0f, 1f)
        drawPath(
            path = segment.outline().toPath(origin, height),
            color = ink.primary,
            alpha = UNLIT_ALPHA + (1f - UNLIT_ALPHA) * share,
        )
    }
}

private fun DrawScope.drawColon(origin: Offset, height: Float, ink: ClockInk) {
    COLON_CENTERS.forEach { center ->
        val top = center - THICKNESS / 2f
        val bottom = center + THICKNESS / 2f
        val square = listOf(Offset(0f, top), Offset(THICKNESS, top), Offset(THICKNESS, bottom), Offset(0f, bottom))
        drawPath(square.toPath(origin, height), ink.primary)
    }
}

private fun Segment.outline(): List<Offset> {
    val right = SegmentGlyphs.DIGIT_WIDTH - THICKNESS / 2f
    val left = THICKNESS / 2f
    val low = 1f - THICKNESS / 2f
    return when (this) {
        Segment.Top -> across(left, right, left)
        Segment.Middle -> across(left, right, MIDDLE)
        Segment.Bottom -> across(left, right, low)
        Segment.UpperLeft -> down(left, left, MIDDLE)
        Segment.UpperRight -> down(right, left, MIDDLE)
        Segment.LowerLeft -> down(left, MIDDLE, low)
        Segment.LowerRight -> down(right, MIDDLE, low)
    }
}

private fun across(from: Float, to: Float, y: Float): List<Offset> {
    val half = THICKNESS / 2f
    val start = from + JOINT
    val end = to - JOINT
    return listOf(
        Offset(start, y),
        Offset(start + half, y - half),
        Offset(end - half, y - half),
        Offset(end, y),
        Offset(end - half, y + half),
        Offset(start + half, y + half),
    )
}

private fun down(x: Float, from: Float, to: Float): List<Offset> = across(from, to, x).map { Offset(it.y, it.x) }

private fun List<Offset>.toPath(origin: Offset, height: Float): Path = Path().also { path ->
    forEachIndexed { index, point ->
        val x = origin.x + (point.x + (1f - point.y) * SegmentGlyphs.SLANT) * height
        val y = origin.y + point.y * height
        if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
}

private const val THICKNESS = 0.13f
private const val JOINT = 0.018f
private const val MIDDLE = 0.5f
private const val UNLIT_ALPHA = 0.12f
private val COLON_CENTERS = listOf(0.32f, 0.68f)

@Preview
@Composable
private fun SegmentsFacePreview() {
    DastLauncherTheme { SegmentsFace(ClockParts.of("14:30"), surfaceInk(), ClockSize.Header) }
}
