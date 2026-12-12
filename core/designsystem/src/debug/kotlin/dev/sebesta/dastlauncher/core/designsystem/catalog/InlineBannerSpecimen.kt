package dev.sebesta.dastlauncher.core.designsystem.catalog

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import dev.sebesta.dastlauncher.core.designsystem.component.Backdrop
import dev.sebesta.dastlauncher.core.designsystem.component.InlineBanner
import dev.sebesta.dastlauncher.core.designsystem.preview.PreviewConditions
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing

@Composable
internal fun InlineBannerSpecimen() {
    OnSurface {
        InlineBanner(
            modifier = Modifier.padding(Spacing.Large),
            title = "Contacts",
            message = "Allow access to contacts to find people from search.",
            confirmLabel = "Allow",
            onConfirm = {},
            dismissLabel = "Turn off",
            onDismiss = {},
        )
    }
    OnSampleWallpaper {
        InlineBanner(
            modifier = Modifier.padding(Spacing.Large),
            message = "DastLauncher is not your home screen yet.",
            confirmLabel = "Set as home",
            onConfirm = {},
            dismissLabel = "Not now",
            onDismiss = {},
            backdrop = Backdrop.Wallpaper,
        )
    }
}

@PreviewConditions
@Composable
private fun InlineBannerPreview() {
    SpecimenPreview { InlineBannerSpecimen() }
}
