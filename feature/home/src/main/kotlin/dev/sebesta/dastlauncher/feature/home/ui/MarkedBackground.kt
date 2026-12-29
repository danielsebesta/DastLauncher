package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color

private const val CELLS = 6
private const val LINE_ALPHA = 0.4f

@Composable
internal fun Modifier.markedBackground(color: Color): Modifier {
    val filled = background(color)
    if (LocalBuildMark.current == null) return filled
    return filled.drawBehind {
        val line = Color.White.copy(alpha = LINE_ALPHA)
        repeat(CELLS - 1) { step ->
            val x = size.width * (step + 1) / CELLS
            val y = size.height * (step + 1) / CELLS
            drawLine(line, Offset(x, 0f), Offset(x, size.height))
            drawLine(line, Offset(0f, y), Offset(size.width, y))
        }
    }
}
