package dev.sebesta.dastlauncher.core.designsystem.catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import dev.sebesta.dastlauncher.core.designsystem.R
import dev.sebesta.dastlauncher.core.designsystem.component.AppIconContainer
import dev.sebesta.dastlauncher.core.designsystem.component.ProfileBadge
import dev.sebesta.dastlauncher.core.designsystem.preview.PreviewConditions
import dev.sebesta.dastlauncher.core.designsystem.preview.SampleAppIcon
import dev.sebesta.dastlauncher.core.designsystem.preview.SampleIconColors
import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing

@Composable
internal fun AppIconContainerSpecimen() {
    OnSampleWallpaper {
        IconRow(plate = false)
        IconRow(plate = true)
    }
}

@Composable
private fun IconRow(plate: Boolean) {
    FlowRow(
        modifier = Modifier.padding(Spacing.Large),
        horizontalArrangement = Arrangement.spacedBy(Spacing.Large),
        verticalArrangement = Arrangement.spacedBy(Spacing.Large),
    ) {
        AppIconShape.entries.forEachIndexed { index, shape ->
            AppIconContainer(
                shape = shape,
                plate = plate,
                badge = if (index == 0) {
                    { ProfileBadge(painter = painterResource(R.drawable.designsystem_ic_work)) }
                } else {
                    null
                },
            ) {
                SampleAppIcon(color = SampleIconColors[index % SampleIconColors.size], letter = shape.name.take(1))
            }
        }
    }
}

@PreviewConditions
@Composable
private fun AppIconContainerPreview() {
    SpecimenPreview { AppIconContainerSpecimen() }
}
