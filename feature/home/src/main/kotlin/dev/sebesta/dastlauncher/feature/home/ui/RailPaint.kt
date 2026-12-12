package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import dev.sebesta.dastlauncher.feature.home.rail.WaveReach

/** What the rail draws with, in pixels: its colour, the wave and the sizes of the glyphs. */
internal class RailPaint(
    val color: Color,
    val waveReach: WaveReach,
    val glyphInset: Float,
    val starSize: Float,
    val circleRadius: Float,
    val dotRadius: Float,
    val thinPitch: Float,
)

@Composable
internal fun rememberRailPaint(): RailPaint {
    val density = LocalDensity.current
    val color = onWallpaper()
    return remember(density, color) {
        with(density) {
            RailPaint(
                color = color,
                waveReach = WaveReach(
                    base = HomeTokens.WaveBase.toPx(),
                    deadZone = HomeTokens.WaveDeadZone.toPx(),
                    cap = HomeTokens.WaveCap.toPx(),
                ),
                glyphInset = HomeTokens.GlyphEdgeInset.toPx(),
                starSize = HomeTokens.StarGlyphSize.toPx(),
                circleRadius = HomeTokens.SymbolsGlyphRadius.toPx(),
                dotRadius = HomeTokens.DotRadius.toPx(),
                // Bigger glyphs need more room before every second one has to give way to a dot.
                thinPitch = HomeTokens.ThinningPitch.toPx() *
                    density.fontScale.coerceIn(1f, HomeTokens.MAX_GLYPH_FONT_SCALE),
            )
        }
    }
}
