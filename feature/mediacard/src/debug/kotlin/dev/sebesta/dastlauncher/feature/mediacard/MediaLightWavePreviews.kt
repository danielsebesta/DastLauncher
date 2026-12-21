package dev.sebesta.dastlauncher.feature.mediacard

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.feature.mediacard.preview.MediaCardPreviewTheme
import dev.sebesta.dastlauncher.feature.mediacard.preview.PreviewMediaCardConditions

@PreviewMediaCardConditions
@Composable
private fun MediaLightWaveFallbackPreview() {
    MediaCardPreviewTheme {
        val color = MaterialTheme.colorScheme.onSurface
        Canvas(modifier = Modifier.fillMaxWidth().height(Sizes.MinTouchTarget * 2)) {
            val origin = Offset(size.width - Sizes.MinTouchTarget.toPx(), size.height / 2f)
            GradientLightWavePainter.draw(this, origin, progress = 0.4f, color = color)
        }
    }
}
