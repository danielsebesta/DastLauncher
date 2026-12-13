package dev.sebesta.dastlauncher.feature.mediacard

import androidx.compose.runtime.Composable
import dev.sebesta.dastlauncher.feature.mediacard.preview.MediaCardPreviewData
import dev.sebesta.dastlauncher.feature.mediacard.preview.MediaCardPreviewTheme
import dev.sebesta.dastlauncher.feature.mediacard.preview.PreviewMediaCardConditions

@PreviewMediaCardConditions
@Composable
private fun MediaCardPreview() {
    MediaCardPreviewTheme {
        MediaCard(state = MediaCardPreviewData.playing, onEvent = {})
    }
}
