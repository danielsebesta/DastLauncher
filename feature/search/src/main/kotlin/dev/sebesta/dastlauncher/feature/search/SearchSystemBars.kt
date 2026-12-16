package dev.sebesta.dastlauncher.feature.search

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import dev.sebesta.dastlauncher.core.designsystem.systembars.RequestSystemBarBackdrop
import dev.sebesta.dastlauncher.core.designsystem.systembars.SystemBarBackdrop
import dev.sebesta.dastlauncher.core.designsystem.systembars.SystemBarLayer

/**
 * Status- and navigation-bar icons that follow the search surface rather than the wallpaper under it (polish audit
 * S1): dark icons on a light surface, light icons on a dark one. Search asks as an overlay, so home's request for the
 * wallpaper under it cannot win while search is open, whichever recomposes last (night lane, bug 4); home's comes
 * back when search closes.
 */
@Composable
internal fun ApplySearchSystemBars() {
    RequestSystemBarBackdrop(SystemBarBackdrop.overSurface(MaterialTheme.colorScheme.surface), SystemBarLayer.Overlay)
}
