package dev.sebesta.dastlauncher.core.ui.rail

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
import dev.sebesta.dastlauncher.core.designsystem.component.Backdrop
import dev.sebesta.dastlauncher.core.designsystem.component.compactLetterBubbleDiameter
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.model.RailSize
import kotlin.math.roundToInt

class RailPaint(
    color: State<Color>,
    accent: State<Color>,
    val glyphInset: Float,
    val starSize: Float,
    val gearSize: Float,
    val glyphShadowRadius: Float,
    val glyphShadowDy: Float,
    val shadowAlpha: Float = RailTokens.GLYPH_SHADOW_ALPHA,
    val bubbleDiameter: Float = 0f,
    val dotRadius: Float = 0f,
) {
    val color: Color by color
    val accent: Color by accent
    val starPath = Path()
    val gearPath = Path()

    private val glyphShadows = Array(SHADOW_STEPS + 1) { step ->
        Shadow(
            color = Color.Black.copy(alpha = step.toFloat() / SHADOW_STEPS * shadowAlpha),
            offset = Offset(0f, glyphShadowDy),
            blurRadius = glyphShadowRadius,
        )
    }

    fun glyphShadow(alpha: Float): Shadow = glyphShadows[(alpha.coerceIn(0f, 1f) * SHADOW_STEPS).roundToInt()]
}

private const val SHADOW_STEPS = 32

@Composable
fun rememberRailPaint(
    pitch: Float,
    backdrop: Backdrop = Backdrop.Wallpaper,
    size: RailSize = RailSize.Default,
): RailPaint {
    val density = LocalDensity.current
    val effects = MaterialTheme.motionScheme.defaultEffectsSpec<Color>()
    val onWallpaper = backdrop == Backdrop.Wallpaper
    val scheme = MaterialTheme.colorScheme
    val letters = if (onWallpaper) DastTheme.onWallpaperColors.onWallpaper else scheme.onSurface
    val highlight = if (onWallpaper) DastTheme.onWallpaperColors.accents.accent else scheme.primary
    val color = animateColorAsState(letters, effects, label = "rail letters")
    val accent = animateColorAsState(
        highlight.takeOrElse { scheme.primary },
        effects,
        label = "rail accent",
    )
    return remember(density, color, accent, pitch, onWallpaper, size) {
        with(density) {
            RailPaint(
                color = color,
                accent = accent,
                glyphInset = RailTokens.GlyphEdgeInset.toPx(),
                starSize = railSymbolPx(RailTokens.StarGlyphSize * size.glyphScale, pitch),
                gearSize = railSymbolPx(RailTokens.GearGlyphSize * size.glyphScale, pitch),
                glyphShadowRadius = RailTokens.GlyphShadowRadius.toPx(),
                glyphShadowDy = RailTokens.GlyphShadowDy.toPx(),
                shadowAlpha = if (onWallpaper) RailTokens.GLYPH_SHADOW_ALPHA else 0f,
                bubbleDiameter = Sizes.LetterBubbleCompact.toPx(),
                dotRadius = RailTokens.DotSize.toPx() * size.glyphScale / 2f,
            )
        }
    }
}

fun waveShape(density: Density): WaveShape = with(density) {
    WaveShape(
        restInset = RailTokens.GlyphEdgeInset.toPx(),
        lead = RailTokens.WaveLead.toPx(),
        margin = bubbleRoom(density).toPx(),
        give = RailTokens.WaveGive.toPx(),
        tipRadius = RailTokens.WaveTipRadius.toPx(),
        reachShare = RailTokens.WAVE_REACH_SHARE,
    )
}

private fun bubbleRoom(density: Density) =
    RailTokens.BubbleLetterGap + compactLetterBubbleDiameter(density) + RailTokens.BubbleEdgePadding

fun bubblePath(density: Density): BubblePath = with(density) {
    BubblePath(
        letterGap = RailTokens.BubbleLetterGap.toPx(),
        fingerGap = RailTokens.BubbleFingerGap.toPx(),
        edgePadding = RailTokens.BubbleEdgePadding.toPx(),
        tremble = RailTokens.BubbleTremble.toPx(),
        hopLift = RailTokens.BubbleHopLift.toPx(),
    )
}

@Composable
fun rememberWaveShape(): WaveShape {
    val density = LocalDensity.current
    return remember(density) { waveShape(density) }
}
