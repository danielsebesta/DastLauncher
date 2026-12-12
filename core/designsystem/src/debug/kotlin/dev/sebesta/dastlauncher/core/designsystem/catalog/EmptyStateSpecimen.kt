package dev.sebesta.dastlauncher.core.designsystem.catalog

import androidx.compose.runtime.Composable
import dev.sebesta.dastlauncher.core.designsystem.component.Backdrop
import dev.sebesta.dastlauncher.core.designsystem.component.EmptyState
import dev.sebesta.dastlauncher.core.designsystem.preview.PreviewConditions

@Composable
internal fun EmptyStateSpecimen() {
    OnSampleWallpaper {
        EmptyState(title = "All apps are hidden", actionLabel = "Show hidden apps")
    }
    OnSurface {
        EmptyState(
            title = "No results",
            message = "Try a shorter word, or search the web.",
            backdrop = Backdrop.Surface,
        )
    }
}

@PreviewConditions
@Composable
private fun EmptyStatePreview() {
    SpecimenPreview { EmptyStateSpecimen() }
}
