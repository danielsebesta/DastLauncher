package dev.sebesta.dastlauncher.core.designsystem.wallpaper

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import dev.sebesta.dastlauncher.core.designsystem.theme.LocalOnWallpaperColors
import dev.sebesta.dastlauncher.core.designsystem.theme.LocalWallpaperHint

/**
 * The home dim (design brief section 5, layer 2): a black overlay of [dim] over the wallpaper behind [content], with
 * the on-wallpaper roles resolved against the dimmed wallpaper, so text needs no box of its own. The dim drawn is
 * [effectiveWallpaperDim]: the user's, raised over a mid-tone wallpaper until the clock keeps 3:1.
 *
 * @param dim the user's dim, from 0 (none) to 1 (black).
 */
@Composable
fun WallpaperDim(dim: Float, modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    val hint = LocalWallpaperHint.current
    val amount = remember(hint, dim) { effectiveWallpaperDim(hint, dim) }
    val density = LocalDensity.current.density
    val outer = LocalOnWallpaperColors.current
    val colors = remember(hint, amount, density, outer) {
        resolveOnWallpaperColors(hint, amount, density)
            .withAccents(outer.lightWallpaperAccents, outer.darkWallpaperAccents)
    }
    Box(modifier.drawBehind { if (amount > 0f) drawRect(Color.Black.copy(alpha = amount)) }) {
        CompositionLocalProvider(LocalOnWallpaperColors provides colors) { content() }
    }
}
