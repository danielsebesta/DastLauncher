package dev.sebesta.dastlauncher.core.designsystem.catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import dev.sebesta.dastlauncher.core.designsystem.R
import dev.sebesta.dastlauncher.core.designsystem.component.ProfileBadge
import dev.sebesta.dastlauncher.core.designsystem.preview.PreviewConditions
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing

@Composable
internal fun ProfileBadgeSpecimen() {
    OnSampleWallpaper {
        Row(
            modifier = Modifier.padding(Spacing.Large),
            horizontalArrangement = Arrangement.spacedBy(Spacing.Large),
        ) {
            ProfileBadge(painter = painterResource(R.drawable.designsystem_ic_work))
            ProfileBadge(painter = painterResource(R.drawable.designsystem_ic_work), tint = Color.Unspecified)
        }
    }
}

@PreviewConditions
@Composable
private fun ProfileBadgePreview() {
    SpecimenPreview { ProfileBadgeSpecimen() }
}
