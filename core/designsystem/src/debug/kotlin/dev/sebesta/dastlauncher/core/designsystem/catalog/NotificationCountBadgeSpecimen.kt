package dev.sebesta.dastlauncher.core.designsystem.catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import dev.sebesta.dastlauncher.core.designsystem.component.NotificationCountBadge
import dev.sebesta.dastlauncher.core.designsystem.preview.PreviewConditions
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing

@Composable
internal fun NotificationCountBadgeSpecimen() {
    OnSampleWallpaper {
        Row(
            modifier = Modifier.padding(Spacing.Large),
            horizontalArrangement = Arrangement.spacedBy(Spacing.Large),
        ) {
            NotificationCountBadge(count = 3)
            NotificationCountBadge(count = 99, exceedsCap = true)
        }
    }
}

@PreviewConditions
@Composable
private fun NotificationCountBadgePreview() {
    SpecimenPreview { NotificationCountBadgeSpecimen() }
}
