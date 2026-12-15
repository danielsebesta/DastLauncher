package dev.sebesta.dastlauncher.core.designsystem.component

import androidx.compose.foundation.Canvas
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme

/**
 * How far content rises as it fades in, as a fraction of the content's height. The theme-apply reveal
 * (parity C14) reads it so feature code keeps no motion literal of its own.
 */
const val THEME_REVEAL_RISE_FRACTION = 0.08f

/**
 * A diagonal band of light crossing the surface, for the theme-apply reveal (parity C14). [progress] runs
 * 0 to 1 while the band travels from the top-start corner to the bottom-end one; outside that range
 * nothing is drawn. The band takes the lightest surface tone of the current scheme, so it reads as a
 * sweep in both light and dark themes. It is decorative: it takes no touches and has no semantics.
 */
@Composable
fun ThemeSweep(
    progress: Float,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val bandColor = if (scheme.surface.luminance() > SURFACE_LIGHT_LUMINANCE) {
        scheme.surfaceContainerLowest
    } else {
        scheme.surfaceContainerHighest
    }
    Canvas(modifier) {
        drawSweep(progress = progress, color = bandColor)
    }
}

private fun DrawScope.drawSweep(progress: Float, color: Color) {
    val offRange = progress <= 0f || progress >= 1f
    if (offRange || size.width <= 0f || size.height <= 0f) return
    val diagonal = size.width + size.height
    val halfBand = diagonal * SWEEP_BAND_FRACTION
    // The gradient axis runs along (1, 1) so its parameter tracks s = x + y, the band's travel coordinate.
    val axis = diagonal + 2f * halfBand
    val start = Offset(-halfBand, -halfBand)
    val end = Offset(start.x + axis, start.y + axis)
    val bandCenter = -halfBand + (diagonal + 2f * halfBand) * progress
    val tCenter = (bandCenter + 2f * halfBand) / (2f * axis)
    val tHalf = halfBand / (2f * axis)
    val lit = color.copy(alpha = SWEEP_ALPHA)
    val brush = Brush.linearGradient(
        *arrayOf(
            (tCenter - tHalf).coerceIn(0f, 1f) to Color.Transparent,
            tCenter.coerceIn(0f, 1f) to lit,
            (tCenter + tHalf).coerceIn(0f, 1f) to Color.Transparent,
        ),
        start = start,
        end = end,
    )
    drawRect(brush = brush)
}

private const val SWEEP_BAND_FRACTION = 0.3f
private const val SWEEP_ALPHA = 0.55f
private const val SURFACE_LIGHT_LUMINANCE = 0.5f

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun ThemeSweepPreview() {
    DastLauncherTheme {
        ThemeSweep(progress = 0.5f, modifier = Modifier)
    }
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun ThemeSweepDarkPreview() {
    DastLauncherTheme(darkTheme = true) {
        ThemeSweep(progress = 0.5f, modifier = Modifier)
    }
}
