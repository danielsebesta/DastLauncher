@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package dev.sebesta.dastlauncher.core.designsystem.component

import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.WavyProgressIndicatorDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme

// LinearWavyProgressIndicator is still experimental in Material 3 1.5.0; this file is the only place that opts in.

/**
 * A determinate progress line that waves while [waving] and lies flat otherwise, as the system media player's does:
 * the wave says "playing" at a glance, and a paused track reads as a still line. With reduced motion it never waves.
 */
@Composable
fun WavyProgressBar(
    progress: () -> Float,
    waving: Boolean,
    color: Color,
    trackColor: Color,
    modifier: Modifier = Modifier,
) {
    val wave = waving && !DastTheme.reducedMotion
    val defaultAmplitude = WavyProgressIndicatorDefaults.indicatorAmplitude
    LinearWavyProgressIndicator(
        progress = progress,
        modifier = modifier,
        color = color,
        trackColor = trackColor,
        amplitude = { fraction -> if (wave) defaultAmplitude(fraction) else 0f },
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
