package dev.sebesta.dastlauncher.feature.mediacard

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.feature.mediacard.preview.MediaCardPreviewTheme
import dev.sebesta.dastlauncher.feature.mediacard.preview.MusicAppSuggestionPreviewData
import dev.sebesta.dastlauncher.feature.mediacard.preview.PreviewMediaCardConditions

@PreviewMediaCardConditions
@Composable
private fun MusicAppSuggestionWiredPreview() {
    MediaCardPreviewTheme {
        Box(modifier = Modifier.padding(Spacing.Large).fillMaxWidth()) {
            MusicAppSuggestionCard(suggestion = MusicAppSuggestionPreviewData.wired, onEvent = {})
        }
    }
}

@PreviewMediaCardConditions
@Composable
private fun MusicAppSuggestionBluetoothPreview() {
    MediaCardPreviewTheme {
        Box(modifier = Modifier.padding(Spacing.Large).fillMaxWidth()) {
            MusicAppSuggestionCard(suggestion = MusicAppSuggestionPreviewData.bluetooth, onEvent = {})
        }
    }
}

@PreviewMediaCardConditions
@Composable
private fun MusicAppSuggestionHiddenPreview() {
    MediaCardPreviewTheme {
        Box(modifier = Modifier.padding(Spacing.Large).fillMaxWidth()) {
            MusicAppSuggestionCard(suggestion = null, onEvent = {})
        }
    }
}
