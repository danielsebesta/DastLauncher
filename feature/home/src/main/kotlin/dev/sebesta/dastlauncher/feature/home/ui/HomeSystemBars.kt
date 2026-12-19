package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import dev.sebesta.dastlauncher.core.designsystem.systembars.RequestSystemBarBackdrop
import dev.sebesta.dastlauncher.core.designsystem.systembars.SystemBarBackdrop
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.effectiveWallpaperDim

@Composable
internal fun ApplyHomeSystemBars(dim: Float, statusBarScrim: Boolean, cover: Color?) {
    val hint = DastTheme.wallpaperHint
    val colors = DastTheme.onWallpaperColors
    val backdrop = if (cover != null) {
        SystemBarBackdrop.overSurface(cover)
    } else {
        val topScrim = if (statusBarScrim) colors.topScrim else Color.Transparent
        SystemBarBackdrop.overWallpaper(
            hint = hint,
            dim = effectiveWallpaperDim(hint, dim),
            statusScrim = topScrim,
        )
    }
    RequestSystemBarBackdrop(backdrop)
}
