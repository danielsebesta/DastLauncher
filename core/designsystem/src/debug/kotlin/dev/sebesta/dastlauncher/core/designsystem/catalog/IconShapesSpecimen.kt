package dev.sebesta.dastlauncher.core.designsystem.catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import dev.sebesta.dastlauncher.core.designsystem.component.AppIconContainer
import dev.sebesta.dastlauncher.core.designsystem.preview.PreviewConditions
import dev.sebesta.dastlauncher.core.designsystem.preview.SampleAppIcon
import dev.sebesta.dastlauncher.core.designsystem.preview.SampleIconColors
import dev.sebesta.dastlauncher.core.designsystem.preview.SampleLegacyIcon
import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing

private val ShownShapes = listOf(AppIconShape.Circle, AppIconShape.Squircle, AppIconShape.Cookie7)

/**
 * The same icons in three of the shapes the user can pick: an adaptive icon, which the shape cuts, above a legacy
 * icon, which sits on a plate in the shape.
 */
@Composable
internal fun IconShapesSpecimen() {
    OnSampleWallpaper {
        Row(
            modifier = Modifier.padding(Spacing.Large),
            horizontalArrangement = Arrangement.spacedBy(Spacing.Large),
        ) {
            ShownShapes.forEachIndexed { index, shape ->
                AppIconContainer(shape = shape, size = Sizes.LetterBubble) {
                    SampleAppIcon(color = SampleIconColors[index], letter = shape.name.take(1))
                }
            }
        }
        Row(
            modifier = Modifier.padding(Spacing.Large),
            horizontalArrangement = Arrangement.spacedBy(Spacing.Large),
        ) {
            ShownShapes.forEachIndexed { index, shape ->
                AppIconContainer(shape = shape, plate = true, size = Sizes.LetterBubble) {
                    SampleLegacyIcon(color = SampleIconColors[index])
                }
            }
        }
    }
}

@PreviewConditions
@Composable
private fun IconShapesPreview() {
    SpecimenPreview { IconShapesSpecimen() }
}
