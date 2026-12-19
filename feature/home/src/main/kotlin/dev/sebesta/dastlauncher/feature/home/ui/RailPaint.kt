package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.feature.home.rail.WaveShape
import kotlin.math.roundToInt

internal class RailPaint(
    val color: Color,
    val accent: Color,
    val glyphInset: Float,
    val starSize: Float,
    val circleRadius: Float,
    val gearSize: Float,
    val dotRadius: Float,
    val thinPitch: Float,
    val glyphShadowRadius: Float,
    val glyphShadowDy: Float,
    val bubbleDiameter: Float = 0f,
) {
    val starPath = Path()
    val gearPath = Path()

    private val glyphShadows = Array(SHADOW_STEPS + 1) { step ->
        Shadow(
            color = Color.Black.copy(alpha = step.toFloat() / SHADOW_STEPS * HomeTokens.GLYPH_SHADOW_ALPHA),
            offset = Offset(0f, glyphShadowDy),
            blurRadius = glyphShadowRadius,
        )
    }

    fun glyphShadow(alpha: Float): Shadow = glyphShadows[(alpha.coerceIn(0f, 1f) * SHADOW_STEPS).roundToInt()]
}

private const val SHADOW_STEPS = 32

@Composable
internal fun rememberRailPaint(): RailPaint {
    val density = LocalDensity.current
    val color = DastTheme.onWallpaperColors.onWallpaper
    val accent = DastTheme.onWallpaperColors.accents.accent.takeOrElse { MaterialTheme.colorScheme.primary }
    return remember(density, color, accent) {
        with(density) {
            RailPaint(
                color = color,
                accent = accent,
                glyphInset = HomeTokens.GlyphEdgeInset.toPx(),
                starSize = HomeTokens.StarGlyphSize.toPx(),
                circleRadius = HomeTokens.SymbolsGlyphRadius.toPx(),
                gearSize = HomeTokens.GearGlyphSize.toPx(),
                dotRadius = HomeTokens.DotRadius.toPx(),
                thinPitch = HomeTokens.ThinningPitch.toPx() *
                    density.fontScale.coerceIn(1f, HomeTokens.MAX_GLYPH_FONT_SCALE),
                glyphShadowRadius = HomeTokens.GlyphShadowRadius.toPx(),
                glyphShadowDy = HomeTokens.GlyphShadowDy.toPx(),
                bubbleDiameter = Sizes.LetterBubbleCompact.toPx(),
            )
        }
    }
}

internal fun waveShare(reducedEffects: Boolean): Float = if (reducedEffects) HomeTokens.REDUCED_WAVE_SHARE else 1f

internal fun waveShape(density: Density, reducedEffects: Boolean): WaveShape = with(density) {
    WaveShape(
        base = HomeTokens.WaveBase.toPx(),
        restInset = HomeTokens.GlyphEdgeInset.toPx(),
        gap = HomeTokens.BubbleGap.toPx(),
        glyphHalfWidth = HomeTokens.GlyphHalfWidth.toPx(),
        margin = HomeTokens.WaveEdgeMargin.toPx(),
        share = waveShare(reducedEffects),
    )
}

@Composable
internal fun rememberWaveShape(): WaveShape {
    val density = LocalDensity.current
    val reducedEffects = DastTheme.reducedEffects
    return remember(density, reducedEffects) { waveShape(density, reducedEffects) }
}
