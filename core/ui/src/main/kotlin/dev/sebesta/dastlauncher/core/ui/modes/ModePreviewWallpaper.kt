package dev.sebesta.dastlauncher.core.ui.modes

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import dev.sebesta.dastlauncher.core.designsystem.theme.LocalWallpaperHint
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.WallpaperDim
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.WallpaperHint
import dev.sebesta.dastlauncher.core.model.ModeBackground

@Composable
fun ModeBackground.color(): Color? = when (this) {
    ModeBackground.Wallpaper -> null
    ModeBackground.Black -> Color.Black
    ModeBackground.Surface -> MaterialTheme.colorScheme.surface
    ModeBackground.Slate -> Slate
    ModeBackground.Moss -> Moss
    ModeBackground.Clay -> Clay
}

fun Color.prefersDarkIcons() = luminance() >= CROSSOVER

@Composable
fun SolidModeSurface(
    color: Color,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    CompositionLocalProvider(LocalWallpaperHint provides WallpaperHint(listOf(color), color.prefersDarkIcons())) {
        WallpaperDim(dim = 0f, modifier = modifier.background(color), content = content)
    }
}

private val Slate = Color(0xFF344451)
private val Moss = Color(0xFF3B493B)
private val Clay = Color(0xFFD8B8A0)
private const val CROSSOVER = 0.179f
