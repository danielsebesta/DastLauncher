package dev.sebesta.dastlauncher.core.designsystem.wallpaper

import androidx.compose.runtime.Immutable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.TextStyle

/**
 * The custom colour roles for content drawn straight on the wallpaper. Material 3 assumes content sits on a
 * surface; on home it does not, so these replace `onSurface` and `onSurfaceVariant` there.
 *
 * @property onWallpaper labels and icons.
 * @property onWallpaperVariant secondary text such as a notification preview.
 * @property onWallpaperMuted the quieter tone of large text such as the clock's minutes: [onWallpaper] at the clock's
 *   muted share, raised over a mid-tone wallpaper until it keeps 3:1 (night lane, bug 8).
 * @property scrim drawn behind a text region that must reach 4.5:1 over a busy wallpaper, such as a heading; a row
 *   carries no scrim at rest and leans on [shadow] instead (maintainer, 2026-12-15).
 * @property topScrim the soft top-edge gradient behind the status bar: the scrim tone at a fixed subtle alpha,
 *   dark over dark wallpapers and light over light ones, so it always sits opposite the status-bar icon tone.
 * @property headerScrim the soft gradient home draws behind the glance header, as part of the wallpaper layer rather
 *   than a plate behind the text: the scrim tone at the alpha the header's text needs over the worst pixel the
 *   wallpaper may have there, or transparent when every colour the wallpaper reports already reads with a wide margin,
 *   so a dark wallpaper is never darkened (night lane, bug 8).
 * @property shadow a soft halo in the opposite tone that lifts text and glyphs off a busy wallpaper, strong enough
 *   to carry a row on its own now that rows draw no container at rest.
 * @property container the tone of the rounded plate a row shows only while it is in use: pressed, hovered, focused
 *   or dragged (see [wallpaperRowContainer]). At rest it is not drawn at all.
 * @property lightWallpaperAccents the accent roles for a light wallpaper (dark text): the light scheme's.
 * @property darkWallpaperAccents the accent roles for a dark wallpaper (light text): the dark scheme's.
 */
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
    /**
     * The accent roles for a control on this wallpaper, from the scheme that matches it: dark under light text, light
     * under dark text (see [WallpaperAccents]).
     */
    val accents: WallpaperAccents
        get() = if (onWallpaper.luminance() > LIGHT_TEXT_LUMINANCE) darkWallpaperAccents else lightWallpaperAccents

    /** [style] with the on-wallpaper shadow, for text drawn straight on the wallpaper. */
    fun shadowed(style: TextStyle): TextStyle = style.copy(shadow = shadow)
}

/**
 * The halo is sized in dp, so a label is lifted off the wallpaper the same on every screen density: a pixel-sized blur
 * all but vanished on a dense phone (polish audit, 2026-12-15).
 */
private const val SHADOW_OFFSET_DP = 1f
private const val SHADOW_BLUR_DP = 4f
private const val SHADOW_ALPHA = 0.48f

private const val LIGHT_TEXT_LUMINANCE = 0.5f

/**
 * The plate under a row that is being used. It is the scrim tone at a fixed share rather than the adaptive scrim
 * alpha, so a pressed row reads as a control even on a wallpaper whose text needs no scrim.
 */
private const val CONTAINER_ALPHA = 0.24f

/** The halo in [opposite]'s tone, at [density] pixels per dp. */
internal fun onWallpaperShadow(opposite: Color, density: Float) = Shadow(
    color = opposite.copy(alpha = SHADOW_ALPHA),
    offset = Offset(0f, SHADOW_OFFSET_DP * density),
    blurRadius = SHADOW_BLUR_DP * density,
)

internal fun onWallpaperContainer(opposite: Color) = opposite.copy(alpha = CONTAINER_ALPHA)
