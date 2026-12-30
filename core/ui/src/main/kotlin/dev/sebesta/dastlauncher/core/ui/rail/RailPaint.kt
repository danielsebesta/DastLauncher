package dev.sebesta.dastlauncher.core.ui.rail

import androidx.compose.animation.animateColorAsState
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.core.graphics.ColorUtils
import dev.sebesta.dastlauncher.core.designsystem.component.Backdrop
import dev.sebesta.dastlauncher.core.designsystem.component.compactLetterBubbleDiameter
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.OnWallpaperColors
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.overlayScrimColor
import dev.sebesta.dastlauncher.core.model.RailLook
import kotlin.math.roundToInt

class RailPaint(
    color: State<Color>,
    accent: State<Color>,
    shadow: State<Color>,
    val glyphInset: Float,
    val starSize: Float,
    val gearSize: Float,
    val glyphShadowRadius: Float,
    val glyphShadowDy: Float,
    val bubbleDiameter: Float = 0f,
    val dotRadius: Float = 0f,
) {
    val color: Color by color
    val accent: Color by accent
    val shadow: Color by shadow
    val starPath = Path()
    val gearPath = Path()

    private val glyphShadows = arrayOfNulls<Shadow>(SHADOW_STEPS + 1)
    private var glyphShadowsColor = Color.Unspecified

    fun glyphShadow(alpha: Float): Shadow {
        val base = shadow
        if (base != glyphShadowsColor) {
            glyphShadows.fill(null)
            glyphShadowsColor = base
        }
        val step = (alpha.coerceIn(0f, 1f) * SHADOW_STEPS).roundToInt()
        return glyphShadows[step] ?: Shadow(
            color = base.copy(alpha = base.alpha * step / SHADOW_STEPS),
            offset = Offset(0f, glyphShadowDy),
            blurRadius = glyphShadowRadius,
        ).also { glyphShadows[step] = it }
    }
}

private const val SHADOW_STEPS = 32
private const val MIN_LETTER_CONTRAST = 4.5

internal fun ColorScheme.railAccent(): Color {
    val scrim = overlayScrimColor(this)
    val backgrounds = listOf(scrim.compositeOver(Color.Black), scrim.compositeOver(Color.White))
    return listOf(primary, onPrimaryContainer).firstOrNull { candidate ->
        backgrounds.all { ColorUtils.calculateContrast(candidate.toArgb(), it.toArgb()) >= MIN_LETTER_CONTRAST }
    } ?: onSurface
}

@Composable
fun rememberRailPaint(
    pitch: Float,
    backdrop: Backdrop = Backdrop.Wallpaper,
    look: RailLook = RailLook(),
): RailPaint {
    val density = LocalDensity.current
    val effects = MaterialTheme.motionScheme.defaultEffectsSpec<Color>()
    val onWallpaper = backdrop == Backdrop.Wallpaper
    val scheme = MaterialTheme.colorScheme
    val letters = if (onWallpaper) DastTheme.onWallpaperColors.onWallpaper else scheme.onSurface
    val highlight = if (onWallpaper) {
        DastTheme.onWallpaperColors.accents.accent
    } else {
        remember(scheme) { scheme.railAccent() }
    }
    val color = animateColorAsState(letters, effects, label = "rail letters")
    val accent = animateColorAsState(
        highlight.takeOrElse { scheme.primary },
        effects,
        label = "rail accent",
    )
    val shadow = animateColorAsState(
        if (onWallpaper) DastTheme.onWallpaperColors.railShadow() else Color.Transparent,
        effects,
        label = "rail shadow",
    )
    return remember(density, color, accent, shadow, pitch, look) {
        with(density) {
            RailPaint(
                color = color,
                accent = accent,
                shadow = shadow,
                glyphInset = RailTokens.GlyphEdgeInset.toPx(),
                starSize = railSymbolPx(RailTokens.StarGlyphSize * look.glyphScale, pitch),
                gearSize = railSymbolPx(RailTokens.GearGlyphSize * look.glyphScale, pitch),
                glyphShadowRadius = RailTokens.GlyphShadowRadius.toPx(),
                glyphShadowDy = RailTokens.GlyphShadowDy.toPx(),
                bubbleDiameter = Sizes.LetterBubbleCompact.toPx(),
                dotRadius = RailTokens.DotSize.toPx() * look.glyphScale / 2f,
            )
        }
    }
}

private fun OnWallpaperColors.railShadow(): Color =
    if (shadow == Shadow.None) Color.Transparent else shadow.color.copy(alpha = RailTokens.GLYPH_SHADOW_ALPHA)

fun waveShape(density: Density): WaveShape = with(density) {
    WaveShape(
        restInset = RailTokens.GlyphEdgeInset.toPx(),
        margin = bubbleRoom(density).toPx(),
        baseShare = RailTokens.WAVE_BASE_SHARE,
        peakShare = RailTokens.WAVE_PEAK_SHARE,
    )
}

private fun bubbleRoom(density: Density) =
    RailTokens.BubbleLetterGap + compactLetterBubbleDiameter(density) + RailTokens.BubbleEdgePadding

fun bubblePath(density: Density): BubblePath = with(density) {
    BubblePath(
        letterGap = RailTokens.BubbleLetterGap.toPx(),
        edgePadding = RailTokens.BubbleEdgePadding.toPx(),
        fingerGap = RailTokens.BubbleFingerGap.toPx(),
    )
}

@Composable
fun rememberWaveShape(): WaveShape {
    val density = LocalDensity.current
    return remember(density) { waveShape(density) }
}
