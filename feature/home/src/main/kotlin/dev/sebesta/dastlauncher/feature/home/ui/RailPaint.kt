package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import dev.sebesta.dastlauncher.core.designsystem.component.compactLetterBubbleDiameter
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.feature.home.rail.BubblePath
import dev.sebesta.dastlauncher.feature.home.rail.WaveShape
import kotlin.math.roundToInt

internal class RailPaint(
    color: State<Color>,
    accent: State<Color>,
    val glyphInset: Float,
    val starSize: Float,
    val gearSize: Float,
    val glyphShadowRadius: Float,
    val glyphShadowDy: Float,
    val bubbleDiameter: Float = 0f,
) {
    val color: Color by color
    val accent: Color by accent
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
internal fun rememberRailPaint(pitch: Float): RailPaint {
    val density = LocalDensity.current
    val effects = MaterialTheme.motionScheme.defaultEffectsSpec<Color>()
    val color = animateColorAsState(DastTheme.onWallpaperColors.onWallpaper, effects, label = "rail letters")
    val accent = animateColorAsState(
        DastTheme.onWallpaperColors.accents.accent.takeOrElse { MaterialTheme.colorScheme.primary },
        effects,
        label = "rail accent",
    )
    return remember(density, color, accent, pitch) {
        with(density) {
            RailPaint(
                color = color,
                accent = accent,
                glyphInset = HomeTokens.GlyphEdgeInset.toPx(),
                starSize = railSymbolPx(HomeTokens.StarGlyphSize, pitch),
                gearSize = railSymbolPx(HomeTokens.GearGlyphSize, pitch),
                glyphShadowRadius = HomeTokens.GlyphShadowRadius.toPx(),
                glyphShadowDy = HomeTokens.GlyphShadowDy.toPx(),
                bubbleDiameter = Sizes.LetterBubbleCompact.toPx(),
            )
        }
    }
}

internal fun waveShape(density: Density): WaveShape = with(density) {
    WaveShape(
        restInset = HomeTokens.GlyphEdgeInset.toPx(),
        lead = HomeTokens.WaveLead.toPx(),
        margin = bubbleRoom(density).toPx(),
        give = HomeTokens.WaveGive.toPx(),
        tipRadius = HomeTokens.WaveTipRadius.toPx(),
        reachShare = HomeTokens.WAVE_REACH_SHARE,
    )
}

private fun bubbleRoom(density: Density) =
    HomeTokens.BubbleLetterGap + compactLetterBubbleDiameter(density) + HomeTokens.BubbleEdgePadding

internal fun bubblePath(density: Density): BubblePath = with(density) {
    BubblePath(
        letterGap = HomeTokens.BubbleLetterGap.toPx(),
        fingerGap = HomeTokens.BubbleFingerGap.toPx(),
        edgePadding = HomeTokens.BubbleEdgePadding.toPx(),
        tremble = HomeTokens.BubbleTremble.toPx(),
        hopLift = HomeTokens.BubbleHopLift.toPx(),
    )
}

@Composable
internal fun rememberWaveShape(): WaveShape {
    val density = LocalDensity.current
    return remember(density) { waveShape(density) }
}
