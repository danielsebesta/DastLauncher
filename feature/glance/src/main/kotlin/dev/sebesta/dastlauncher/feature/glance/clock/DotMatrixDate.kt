package dev.sebesta.dastlauncher.feature.glance.clock

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.feature.glance.DotMatrixClockOptions
import kotlin.math.min

private const val DATE_SCALE = 0.38f
private const val DATE_ALPHA = 0.85f

@Composable
internal fun DotMatrixDate(
    text: String,
    ink: ClockInk,
    options: DotMatrixClockOptions,
    modifier: Modifier = Modifier,
) {
    val columns = DotMatrixGlyphs.columnsOf(text).toFloat()
    val preferredCellPx = dotCellPx(ClockSize.Header) * DATE_SCALE
    Canvas(modifier.dotGrid(columns, preferredCellPx)) {
        drawPattern(
            pattern = DotMatrixGlyphs.patternOf(text),
            leaving = null,
            progress = 1f,
            origin = Offset.Zero,
            cellPx = min(preferredCellPx, size.width / columns),
            ink = ink,
            options = options.normalized(),
            litAlpha = DATE_ALPHA,
        )
    }
}

@Preview
@Composable
private fun DotMatrixDatePreview() {
    DastLauncherTheme { DotMatrixDate("17.12.2026", surfaceInk(), DotMatrixClockOptions()) }
}
