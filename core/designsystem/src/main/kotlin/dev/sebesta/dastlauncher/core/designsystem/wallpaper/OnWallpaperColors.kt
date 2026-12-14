package dev.sebesta.dastlauncher.core.designsystem.wallpaper

import androidx.compose.runtime.Immutable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.TextStyle

/**
 * The custom colour roles for content drawn straight on the wallpaper. Material 3 assumes content sits on a
 * surface; on home it does not, so these replace `onSurface` and `onSurfaceVariant` there.
 *
 * @property onWallpaper labels and icons.
 * @property onWallpaperVariant secondary text such as a notification preview.
 * @property scrim drawn behind each text region; transparent when both roles already reach 4.5:1.
 * @property topScrim the soft top-edge gradient behind the status bar: the scrim tone at a fixed subtle alpha,
 *   dark over dark wallpapers and light over light ones, so it always sits opposite the status-bar icon tone.
 * @property shadow a soft halo in the opposite tone that lifts text and glyphs off a busy wallpaper. It is not
 *   counted towards the 4.5:1 floor (customisation spec rule 51); the scrim does that work.
 */
@Immutable
data class OnWallpaperColors(
    val onWallpaper: Color,
    val onWallpaperVariant: Color,
    val scrim: Color,
    val topScrim: Color,
    val shadow: Shadow = Shadow.None,
) {
    /** [style] with the on-wallpaper shadow, for text drawn straight on the wallpaper. */
    fun shadowed(style: TextStyle): TextStyle = style.copy(shadow = shadow)
}

private val ShadowOffset = Offset(0f, 2f)
private const val SHADOW_BLUR = 6f
private const val SHADOW_ALPHA = 0.35f

internal fun onWallpaperShadow(opposite: Color) = Shadow(opposite.copy(alpha = SHADOW_ALPHA), ShadowOffset, SHADOW_BLUR)
