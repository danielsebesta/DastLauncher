package dev.sebesta.dastlauncher.core.designsystem.catalog

import androidx.compose.runtime.Composable
import dev.sebesta.dastlauncher.core.designsystem.component.Backdrop
import dev.sebesta.dastlauncher.core.designsystem.component.SectionHeader
import dev.sebesta.dastlauncher.core.designsystem.preview.PreviewConditions

@Composable
internal fun SectionHeaderSpecimen() {
    OnSampleWallpaper {
        SectionHeader(text = "Ch")
        SectionHeader(text = "#", contentDescription = "Numbers and symbols")
    }
    OnSurface {
        SectionHeader(text = "Appearance", backdrop = Backdrop.Surface)
    }
}

@PreviewConditions
@Composable
private fun SectionHeaderPreview() {
    SpecimenPreview { SectionHeaderSpecimen() }
}
