package dev.sebesta.dastlauncher.core.designsystem.catalog

import androidx.compose.runtime.Composable
import dev.sebesta.dastlauncher.core.designsystem.component.AppIconContainer
import dev.sebesta.dastlauncher.core.designsystem.component.AppRow
import dev.sebesta.dastlauncher.core.designsystem.component.NotificationPreviewLine
import dev.sebesta.dastlauncher.core.designsystem.preview.LocalPreviewDarkTheme
import dev.sebesta.dastlauncher.core.designsystem.preview.PreviewConditions
import dev.sebesta.dastlauncher.core.designsystem.preview.PreviewTheme
import dev.sebesta.dastlauncher.core.designsystem.preview.SampleAppIcon
import dev.sebesta.dastlauncher.core.designsystem.preview.SampleIconColors
import dev.sebesta.dastlauncher.core.designsystem.preview.SampleWallpaper
import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape

@Composable
internal fun OnWallpaperRolesSpecimen() {
    val darkTheme = LocalPreviewDarkTheme.current
    SampleWallpaper.entries.forEachIndexed { index, wallpaper ->
        PreviewTheme(darkTheme = darkTheme, wallpaper = wallpaper) {
            OnSampleWallpaper {
                AppRow(
                    label = wallpaper.name,
                    onClick = {},
                    icon = {
                        AppIconContainer(shape = AppIconShape.Circle) {
                            SampleAppIcon(color = SampleIconColors[index], letter = wallpaper.name.take(1))
                        }
                    },
                    preview = {
                        NotificationPreviewLine(
                            title = "Anna",
                            text = "Contrast stays at 4.5:1 or more",
                            unread =
                            index % 2 == 0,
                        )
                    },
                )
            }
        }
    }
}

@PreviewConditions
@Composable
private fun OnWallpaperRolesPreview() {
    SpecimenPreview { OnWallpaperRolesSpecimen() }
}
