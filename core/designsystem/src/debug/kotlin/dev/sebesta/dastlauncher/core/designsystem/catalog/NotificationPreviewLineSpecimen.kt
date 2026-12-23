package dev.sebesta.dastlauncher.core.designsystem.catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import dev.sebesta.dastlauncher.core.designsystem.component.NotificationPreviewLine
import dev.sebesta.dastlauncher.core.designsystem.preview.PreviewConditions
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing

@Composable
internal fun NotificationPreviewLineSpecimen() {
    OnSampleWallpaper {
        Column(
            modifier = Modifier.padding(Spacing.Large),
            verticalArrangement = Arrangement.spacedBy(Spacing.Small),
        ) {
            NotificationPreviewLine(title = "Anna", text = "Parcel arrives today between 2 and 4 pm", unread = true)
            NotificationPreviewLine(title = "Anna", text = "Backup finished", unread = false)
        }
    }
}

@PreviewConditions
@Composable
private fun NotificationPreviewLinePreview() {
    SpecimenPreview { NotificationPreviewLineSpecimen() }
}
