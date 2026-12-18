@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package dev.sebesta.dastlauncher.core.designsystem.component

import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme

// LinearWavyProgressIndicator is still experimental in Material 3 1.5.0; this file is the only place that opts in.

/**
 * A determinate progress line with the system media player's squiggle on the played part. The wave is always
 * drawn at full amplitude so it reads at a glance; [waving] only animates its phase while playing, a paused
 * track keeps a still squiggle, and reduced motion never animates it. The caller reserves enough height
 * (Sizes.MediaProgressHeight) that the amplitude is not clipped by the container.
 */
@Composable
fun WavyProgressBar(
    progress: () -> Float,
    waving: Boolean,
    color: Color,
    trackColor: Color,
    modifier: Modifier = Modifier,
) {
    val animate = waving && !DastTheme.reducedMotion
    LinearWavyProgressIndicator(
        progress = progress,
        modifier = modifier,
        color = color,
        trackColor = trackColor,
        amplitude = { 1f },
        wavelength = WAVELENGTH,
        waveSpeed = if (animate) WAVE_SPEED else 0.dp,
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

// Shorter and taller than the Material defaults, matching the system player's clearly visible squiggle.
private val WAVELENGTH = 28.dp
private val WAVE_SPEED = 28.dp
