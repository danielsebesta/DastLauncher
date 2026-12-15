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
 * @property scrim drawn behind a text region that must reach 4.5:1 over a busy wallpaper, such as a heading; a row
 *   carries no scrim at rest and leans on [shadow] instead (maintainer, 2026-12-15).
 * @property topScrim the soft top-edge gradient behind the status bar: the scrim tone at a fixed subtle alpha,
 *   dark over dark wallpapers and light over light ones, so it always sits opposite the status-bar icon tone.
 * @property shadow a soft halo in the opposite tone that lifts text and glyphs off a busy wallpaper, strong enough
 *   to carry a row on its own now that rows draw no container at rest.
 * @property container the tone of the rounded plate a row shows only while it is in use: pressed, hovered, focused
 *   or dragged (see [wallpaperRowContainer]). At rest it is not drawn at all.
 */
@Immutable
data class OnWallpaperColors(
    val onWallpaper: Color,
    val onWallpaperVariant: Color,
    val scrim: Color,
    val topScrim: Color,
    val shadow: Shadow = Shadow.None,
    val container: Color = Color.Transparent,
) {
    /** [style] with the on-wallpaper shadow, for text drawn straight on the wallpaper. */
    fun shadowed(style: TextStyle): TextStyle = style.copy(shadow = shadow)
}

private val ShadowOffset = Offset(0f, 2f)

/** Wide enough that a thumbnail or a tight letter stays readable over a photograph. */
private const val SHADOW_BLUR = 8f
private const val SHADOW_ALPHA = 0.45f

/**
 * The plate under a row that is being used. It is the scrim tone at a fixed share rather than the adaptive scrim
 * alpha, so a pressed row reads as a control even on a wallpaper whose text needs no scrim.
 */
private const val CONTAINER_ALPHA = 0.24f

internal fun onWallpaperShadow(opposite: Color) = Shadow(opposite.copy(alpha = SHADOW_ALPHA), ShadowOffset, SHADOW_BLUR)

internal fun onWallpaperContainer(opposite: Color) = opposite.copy(alpha = CONTAINER_ALPHA)
