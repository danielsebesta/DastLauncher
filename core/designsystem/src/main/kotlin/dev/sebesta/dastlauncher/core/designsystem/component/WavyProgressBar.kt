@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package dev.sebesta.dastlauncher.core.designsystem.component

import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme

@Composable
fun WavyProgressBar(
    progress: () -> Float,
    waving: Boolean,
    color: Color,
    trackColor: Color,
    modifier: Modifier = Modifier,
) {
    val width = with(LocalDensity.current) { STROKE.toPx() }
    val stroke = remember(width) { Stroke(width = width, cap = StrokeCap.Round) }
    LinearWavyProgressIndicator(
        progress = progress,
        modifier = modifier,
        color = color,
        trackColor = trackColor,
        stroke = stroke,
        trackStroke = stroke,
        amplitude = { if (waving) 1f else 0f },
        wavelength = WAVELENGTH,
        waveSpeed = if (waving && !DastTheme.reducedMotion) WAVE_SPEED else 0.dp,
    )
}

@Preview(widthDp = 320)
@Composable
private fun WavyProgressBarPreview() {
    DastLauncherTheme {
        val color = MaterialTheme.colorScheme.primary
        WavyProgressBar(
            progress = { PREVIEW_PROGRESS },
            waving = true,
            color = color,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
        )
    }
}

private const val PREVIEW_PROGRESS = 0.4f

private val STROKE = 4.dp
private val WAVELENGTH = 32.dp
private val WAVE_SPEED = 24.dp
