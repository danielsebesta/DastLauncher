package dev.sebesta.dastlauncher.core.designsystem.wallpaper

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * The custom colour roles for content drawn straight on the wallpaper. Material 3 assumes content sits on a
 * surface; on home it does not, so these replace `onSurface` and `onSurfaceVariant` there.
 *
 * @property onWallpaper labels and icons.
 * @property onWallpaperVariant secondary text such as a notification preview.
 * @property scrim drawn behind each text region; transparent when both roles already reach 4.5:1.
 */
@Immutable
data class OnWallpaperColors(
    val onWallpaper: Color,
    val onWallpaperVariant: Color,
    val scrim: Color,
)
