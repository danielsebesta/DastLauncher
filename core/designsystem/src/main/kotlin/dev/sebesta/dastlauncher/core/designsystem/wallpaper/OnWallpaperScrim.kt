package dev.sebesta.dastlauncher.core.designsystem.wallpaper

import androidx.compose.foundation.background
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme

/** Draws the on-wallpaper scrim behind a text region when the wallpaper needs one, and nothing otherwise. */
@Composable
fun Modifier.onWallpaperScrim(shape: Shape = MaterialTheme.shapes.small): Modifier {
    val scrim = DastTheme.onWallpaperColors.scrim
    return if (scrim.alpha > 0f) background(scrim, shape) else this
}
