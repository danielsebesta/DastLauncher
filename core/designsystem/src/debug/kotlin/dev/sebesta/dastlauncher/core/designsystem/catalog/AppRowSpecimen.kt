package dev.sebesta.dastlauncher.core.designsystem.catalog

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import dev.sebesta.dastlauncher.core.designsystem.R
import dev.sebesta.dastlauncher.core.designsystem.component.AppIconContainer
import dev.sebesta.dastlauncher.core.designsystem.component.AppRow
import dev.sebesta.dastlauncher.core.designsystem.component.NotificationPreviewLine
import dev.sebesta.dastlauncher.core.designsystem.component.ProfileBadge
import dev.sebesta.dastlauncher.core.designsystem.preview.PreviewConditions
import dev.sebesta.dastlauncher.core.designsystem.preview.SampleAppIcon
import dev.sebesta.dastlauncher.core.designsystem.preview.SampleIconColors
import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape

@Composable
internal fun AppRowSpecimen() {
    val (green, red, blue, purple) = SampleIconColors
    OnSampleWallpaper {
        AppRow(label = "Calendar", onClick = {}, icon = { SpecimenIcon(green, "C") })
        // In use: the plate a pressed, dragged or chosen row wears over the icon and the label together.
        AppRow(label = "Maps", onClick = {}, icon = { SpecimenIcon(green, "M") }, active = true)
        AppRow(
            label = "Messages",
            onClick = {},
            icon = { SpecimenIcon(red, "M") },
            preview = { NotificationPreviewLine(text = "Anna: Running ten minutes late, sorry", unread = true) },
            notificationCount = 3,
        )
        AppRow(
            label = "Mail",
            onClick = {},
            icon = {
                SpecimenIcon(blue, "M") {
                    ProfileBadge(painter = painterResource(R.drawable.designsystem_ic_work))
                }
            },
            profileLabel = "Work",
            statusTags = listOf("Paused"),
            dimmed = true,
        )
        AppRow(
            label = "A very long application name that needs two lines to fit",
            onClick = {},
            icon = { SpecimenIcon(purple, "A") },
            statusTags = listOf("New"),
        )
    }
}

@Composable
private fun SpecimenIcon(color: Color, letter: String, badge: (@Composable () -> Unit)? = null) {
    AppIconContainer(shape = AppIconShape.Circle, badge = badge) {
        SampleAppIcon(color = color, letter = letter)
    }
}

@PreviewConditions
@Composable
private fun AppRowPreview() {
    SpecimenPreview { AppRowSpecimen() }
}
