package dev.sebesta.dastlauncher.core.designsystem.wallpaper

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance

internal const val MIN_TEXT_CONTRAST = 4.5f

private val LightText = Color(0xFFFFFFFF)
private val LightTextVariant = LightText.copy(alpha = 0.86f)
private val DarkText = Color(0xFF141414)
private val DarkTextVariant = DarkText.copy(alpha = 0.80f)

// White text keeps 4.5:1 over this scrim even on a pure white wallpaper.
private const val FIXED_SCRIM_ALPHA = 0.6f
private const val SCRIM_ALPHA_STEPS = 20

// Subtle enough to read as shading, strong enough to carry the status-bar icons over a bright sky.
private const val TOP_SCRIM_ALPHA = 0.32f

private data class TextPair(val text: Color, val variant: Color, val scrimBase: Color)

private val LightPair = TextPair(LightText, LightTextVariant, scrimBase = Color.Black)
private val DarkPair = TextPair(DarkText, DarkTextVariant, scrimBase = Color.White)

/**
 * Resolves the on-wallpaper roles from the wallpaper's hint and the user's dim setting.
 *
 * The system hint decides between dark and light text, unless the dim makes the other choice read better. When
 * the chosen text falls below 4.5:1 against any of the wallpaper's colours, the smallest scrim that restores it is
 * returned. A wallpaper that reports no colours gets light text on a fixed scrim.
 *
 * @param dim the black overlay the user puts over the wallpaper, from 0 (none) to 1 (black).
 * @param density pixels per dp, for the text halo.
 */
internal fun resolveOnWallpaperColors(hint: WallpaperHint, dim: Float, density: Float = 1f): OnWallpaperColors {
    if (hint.colors.isEmpty()) {
        return OnWallpaperColors(
            onWallpaper = LightPair.text,
            onWallpaperVariant = LightPair.variant,
            scrim = LightPair.scrimBase.copy(alpha = FIXED_SCRIM_ALPHA),
            topScrim = LightPair.scrimBase.copy(alpha = TOP_SCRIM_ALPHA),
            shadow = onWallpaperShadow(LightPair.scrimBase, density),
            container = onWallpaperContainer(LightPair.scrimBase),
        )
    }
    val backgrounds = hint.colors.map { lerp(it, Color.Black, dim.coerceIn(0f, 1f)) }
    val preferred = if (hint.supportsDarkText) listOf(DarkPair, LightPair) else listOf(LightPair, DarkPair)
    val pair = preferred.maxBy { it.worstContrast(backgrounds) }
    return OnWallpaperColors(
        onWallpaper = pair.text,
        onWallpaperVariant = pair.variant,
        scrim = pair.scrimBase.copy(alpha = pair.scrimAlphaFor(backgrounds)),
        topScrim = pair.scrimBase.copy(alpha = TOP_SCRIM_ALPHA),
        shadow = onWallpaperShadow(pair.scrimBase, density),
        container = onWallpaperContainer(pair.scrimBase),
    )
}

private fun TextPair.worstContrast(backgrounds: List<Color>): Float = backgrounds.minOf { background ->
    minOf(contrast(text, background), contrast(variant, background))
}

private fun TextPair.scrimAlphaFor(backgrounds: List<Color>): Float = (0..SCRIM_ALPHA_STEPS)
    .map { step -> step.toFloat() / SCRIM_ALPHA_STEPS }
    .firstOrNull { alpha ->
        val scrimmed = backgrounds.map { scrimBase.copy(alpha = alpha).compositeOver(it) }
        worstContrast(scrimmed) >= MIN_TEXT_CONTRAST
    } ?: 1f

/** WCAG contrast ratio of [foreground], which may be translucent, over an opaque [background]. */
internal fun contrast(foreground: Color, background: Color): Float =
    luminanceContrastRatio(
        foreground.compositeOver(background).luminance().toDouble(),
        background.luminance().toDouble(),
    ).toFloat()
