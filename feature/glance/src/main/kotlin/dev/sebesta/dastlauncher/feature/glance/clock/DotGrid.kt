package dev.sebesta.dastlauncher.feature.glance.clock

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Constraints
import dev.sebesta.dastlauncher.feature.glance.DotMatrixClockOptions
import kotlin.math.min
import kotlin.math.roundToInt

private const val HEIGHT_SHARE = 1.15f
private const val RADIUS_FLOOR = 0.55f

@Composable
@ReadOnlyComposable
internal fun dotCellPx(size: ClockSize): Float = with(LocalDensity.current) {
    clockTextStyle(size, ClockStep.Large, ClockWeight.Heavy).fontSize.toPx() * HEIGHT_SHARE / DotMatrixGlyphs.ROWS
}

internal fun Modifier.dotGrid(columns: Float, preferredCellPx: Float): Modifier = layout { measurable, constraints ->
    val cellPx = min(
        preferredCellPx,
        min(constraints.maxWidth / columns, constraints.maxHeight.toFloat() / DotMatrixGlyphs.ROWS),
    )
    val width = (cellPx * columns).roundToInt().coerceIn(constraints.minWidth, constraints.maxWidth)
    val height = (cellPx * DotMatrixGlyphs.ROWS).roundToInt().coerceIn(constraints.minHeight, constraints.maxHeight)
    val placeable = measurable.measure(Constraints.fixed(width, height))
    layout(width, height) { placeable.place(0, 0) }
}

internal fun DrawScope.drawPattern(
    pattern: List<List<Boolean>>,
    leaving: List<List<Boolean>>?,
    progress: Float,
    origin: Offset,
    cellPx: Float,
    ink: ClockInk,
    options: DotMatrixClockOptions,
    litAlpha: Float = 1f,
) {
    val brightness = options.brightnessPercent / 100f
    val fullRadius = cellPx / 2f * (options.dotSizePercent / 100f)
    pattern.forEachIndexed { row, columns ->
        columns.forEachIndexed { column, lit ->
            val wasLit = leaving?.getOrNull(row)?.getOrNull(column) ?: lit
            val share = when {
                wasLit == lit -> if (lit) 1f else 0f
                lit -> progress
                else -> 1f - progress
            }.coerceIn(0f, 1f)
            val center = Offset(
                x = origin.x + (column + 0.5f) * cellPx,
                y = origin.y + (row + 0.5f) * cellPx,
            )
            if (share > 0f) {
                val alpha = share * brightness * litAlpha
                drawCircle(
                    color = ink.primary.copy(alpha = alpha),
                    radius = fullRadius * (RADIUS_FLOOR + (1f - RADIUS_FLOOR) * share),
                    center = center,
                )
            }
        }
    }
}
