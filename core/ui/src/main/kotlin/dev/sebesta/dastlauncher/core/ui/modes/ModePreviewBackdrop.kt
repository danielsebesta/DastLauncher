package dev.sebesta.dastlauncher.core.ui.modes

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import dev.sebesta.dastlauncher.core.designsystem.component.WallpaperSample
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.WallpaperDim
import dev.sebesta.dastlauncher.core.model.ModeBackground

@Composable
internal fun ModePreviewBackdrop(
    background: ModeBackground,
    dimPercent: Int,
    content: @Composable BoxScope.() -> Unit,
) {
    val color = background.color()
    if (color == null) {
        WallpaperSample(Modifier.fillMaxWidth()) { WallpaperDim(dimPercent / PERCENT, content = content) }
    } else {
        SolidModeSurface(color, Modifier.fillMaxWidth(), content)
    }
}

private const val PERCENT = 100f
