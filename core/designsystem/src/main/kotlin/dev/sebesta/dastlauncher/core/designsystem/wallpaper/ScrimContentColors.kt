package dev.sebesta.dastlauncher.core.designsystem.wallpaper

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import dev.sebesta.dastlauncher.core.designsystem.theme.GLANCE_CLOCK_MUTED_ALPHA
import dev.sebesta.dastlauncher.core.designsystem.theme.LocalOnWallpaperColors

@Composable
fun ProvideScrimContentColors(onScrim: Boolean, content: @Composable () -> Unit) {
    if (!onScrim) {
        content()
        return
    }
    val scheme = MaterialTheme.colorScheme
    val colors = OnWallpaperColors(
        onWallpaper = scheme.onSurface,
        onWallpaperVariant = scheme.onSurfaceVariant,
        onWallpaperMuted = scheme.onSurface.copy(alpha = GLANCE_CLOCK_MUTED_ALPHA),
        scrim = Color.Transparent,
        topScrim = Color.Transparent,
        shadow = Shadow.None,
        lightWallpaperAccents = scheme.wallpaperAccents(),
        darkWallpaperAccents = scheme.wallpaperAccents(),
    )
    CompositionLocalProvider(LocalOnWallpaperColors provides colors, content = content)
}
