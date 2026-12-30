package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.WallpaperDim
import dev.sebesta.dastlauncher.core.ui.modes.color
import dev.sebesta.dastlauncher.feature.home.HomeUiState

@Composable
internal fun HomeReadyBackdrop(state: HomeUiState.Ready, cover: Color?, content: @Composable BoxScope.() -> Unit) {
    val solid = state.modeSwitcher.background.color()
    val dim = if (solid == null) state.preferences.homeDimPercent / PERCENT else 0f
    val statusBarScrim = solid == null && state.preferences.statusBarVisible
    WallpaperDim(dim = dim) {
        ApplyHomeSystemBars(dim = dim, statusBarScrim = statusBarScrim, cover = cover ?: solid)
        StatusBarScrim(visible = statusBarScrim)
        content()
    }
}

private const val PERCENT = 100f
