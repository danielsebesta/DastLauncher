package dev.sebesta.dastlauncher.core.designsystem.wallpaper

import androidx.compose.runtime.Immutable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.TextStyle

@Immutable
data class OnWallpaperColors(
    val onWallpaper: Color,
    val onWallpaperVariant: Color,
    val onWallpaperMuted: Color,
    val scrim: Color,
    val topScrim: Color,
    val headerScrim: Color = Color.Transparent,
    val shadow: Shadow = Shadow.None,
    val container: Color = Color.Transparent,
    val lightWallpaperAccents: WallpaperAccents = WallpaperAccents.Unspecified,
    val darkWallpaperAccents: WallpaperAccents = WallpaperAccents.Unspecified,
) {
    val accents: WallpaperAccents
        get() = if (onWallpaper.luminance() > LIGHT_TEXT_LUMINANCE) darkWallpaperAccents else lightWallpaperAccents

    fun shadowed(style: TextStyle): TextStyle = style.copy(shadow = shadow)
}

private const val SHADOW_OFFSET_DP = 1f
private const val SHADOW_BLUR_DP = 4f
private const val SHADOW_ALPHA = 0.48f

private const val LIGHT_TEXT_LUMINANCE = 0.5f

private const val CONTAINER_ALPHA = 0.24f

internal fun onWallpaperShadow(opposite: Color, density: Float) = Shadow(
    color = opposite.copy(alpha = SHADOW_ALPHA),
    offset = Offset(0f, SHADOW_OFFSET_DP * density),
    blurRadius = SHADOW_BLUR_DP * density,
)

internal fun onWallpaperContainer(opposite: Color) = opposite.copy(alpha = CONTAINER_ALPHA)
