package dev.sebesta.dastlauncher.core.designsystem.wallpaper

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * The accent roles of one dynamic scheme, for a control or glyph drawn on the wallpaper.
 *
 * Controls on the wallpaper take their accent from the scheme whose brightness matches the wallpaper rather than from
 * the app theme (design brief section 11): with a light theme over a dark wallpaper the theme's navy `primary` vanished
 * into the wallpaper and its pale `primaryContainer` was the loudest thing on home (polish audit, 2026-12-15).
 *
 * @property accent a glyph such as the rail's favourites star: the scheme's `primary`.
 * @property container a control such as the Dast Button: the scheme's `primaryContainer`.
 * @property onContainer the glyph on [container].
 */
@Immutable
data class WallpaperAccents(val accent: Color, val container: Color, val onContainer: Color) {
    companion object {
        val Unspecified = WallpaperAccents(Color.Unspecified, Color.Unspecified, Color.Unspecified)
    }
}

/** This scheme's accent roles. */
internal fun ColorScheme.wallpaperAccents() = WallpaperAccents(primary, primaryContainer, onPrimaryContainer)

/**
 * These roles carrying the accents for either kind of wallpaper: [onLight] from the light scheme, [onDark] from the
 * dark one. [OnWallpaperColors.accents] picks the one that matches the text tone.
 */
internal fun OnWallpaperColors.withAccents(onLight: WallpaperAccents, onDark: WallpaperAccents): OnWallpaperColors =
    copy(lightWallpaperAccents = onLight, darkWallpaperAccents = onDark)
