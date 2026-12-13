package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.feature.home.rail.WaveReach

/**
 * What the rail draws with, in pixels: its colours, the wave and the sizes of the glyphs. The glyphs sit on the
 * wallpaper in [color]; the selected one takes the dynamic [accent] (design brief section 6).
 */
internal class RailPaint(
    val color: Color,
    val accent: Color,
    val waveReach: WaveReach,
    val glyphInset: Float,
    val starSize: Float,
    val circleRadius: Float,
    val gearSize: Float,
    val dotRadius: Float,
    val thinPitch: Float,
    val glyphShadowRadius: Float,
    val glyphShadowDy: Float,
)

@Composable
internal fun rememberRailPaint(): RailPaint {
    val density = LocalDensity.current
    val color = DastTheme.onWallpaperColors.onWallpaper
    val accent = MaterialTheme.colorScheme.primary
    val reducedEffects = DastTheme.reducedEffects
    return remember(density, color, accent, reducedEffects) {
        with(density) {
            RailPaint(
                color = color,
                accent = accent,
                waveReach = WaveReach(
                    base = HomeTokens.WaveBase.toPx(),
                    deadZone = HomeTokens.WaveDeadZone.toPx(),
                    cap = HomeTokens.WaveCap.toPx(),
                    share = waveShare(reducedEffects),
                ),
                glyphInset = HomeTokens.GlyphEdgeInset.toPx(),
                starSize = HomeTokens.StarGlyphSize.toPx(),
                circleRadius = HomeTokens.SymbolsGlyphRadius.toPx(),
                gearSize = HomeTokens.GearGlyphSize.toPx(),
                dotRadius = HomeTokens.DotRadius.toPx(),
                // Bigger glyphs need more room before every second one has to give way to a dot.
                thinPitch = HomeTokens.ThinningPitch.toPx() *
                    density.fontScale.coerceIn(1f, HomeTokens.MAX_GLYPH_FONT_SCALE),
                glyphShadowRadius = HomeTokens.GlyphShadowRadius.toPx(),
                glyphShadowDy = HomeTokens.GlyphShadowDy.toPx(),
            )
        }
    }
}

/** The part of the wave reach in use: all of it, or what battery saver leaves. */
internal fun waveShare(reducedEffects: Boolean): Float = if (reducedEffects) HomeTokens.REDUCED_WAVE_SHARE else 1f
