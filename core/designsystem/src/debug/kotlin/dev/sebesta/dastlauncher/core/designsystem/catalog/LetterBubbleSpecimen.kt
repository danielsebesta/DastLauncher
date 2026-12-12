package dev.sebesta.dastlauncher.core.designsystem.catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import dev.sebesta.dastlauncher.core.designsystem.component.LetterBubble
import dev.sebesta.dastlauncher.core.designsystem.preview.PreviewConditions
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing

@Composable
internal fun LetterBubbleSpecimen() {
    OnSampleWallpaper {
        FlowRow(
            modifier = Modifier.padding(Spacing.Large),
            horizontalArrangement = Arrangement.spacedBy(Spacing.Large),
            verticalArrangement = Arrangement.spacedBy(Spacing.Large),
        ) {
            listOf("A", "Č", "Ch", "#").forEach { LetterBubble(letter = it) }
        }
    }
}

@PreviewConditions
@Composable
private fun LetterBubblePreview() {
    SpecimenPreview { LetterBubbleSpecimen() }
}
