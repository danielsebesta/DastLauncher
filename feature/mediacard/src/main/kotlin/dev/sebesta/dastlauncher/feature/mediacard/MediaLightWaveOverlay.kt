package dev.sebesta.dastlauncher.feature.mediacard

import android.os.Build
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme

@Composable
internal fun MediaLightWaveOverlay(
    wave: MediaLightWave,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.onSecondaryContainer,
) {
    val reducedMotion = DastTheme.reducedMotion
    val spec = MaterialTheme.motionScheme.slowEffectsSpec<Float>()
    var overlayInRoot by remember { mutableStateOf(Offset.Zero) }
    LaunchedEffect(wave, wave.pulses, reducedMotion) {
        if (wave.pulses == 0 || reducedMotion) return@LaunchedEffect
        wave.progress.snapTo(0f)
        wave.progress.animateTo(1f, spec)
    }
    val painter = remember { mediaLightWavePainter() }
    Box(
        modifier = modifier
            .onGloballyPositioned { overlayInRoot = it.positionInRoot() }
            .drawWithCache {
                onDrawBehind {
                    val progress = wave.progress.value
                    if (reducedMotion || progress >= 1f || !wave.originInRoot.isSpecified) return@onDrawBehind
                    painter.draw(this, wave.originInRoot - overlayInRoot, progress, color)
                }
            },
    )
}

internal fun interface MediaLightWavePainter {
    fun draw(scope: DrawScope, origin: Offset, progress: Float, color: Color)
}

private fun mediaLightWavePainter(): MediaLightWavePainter =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) SparkleLightWavePainter() else GradientLightWavePainter
