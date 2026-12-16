package dev.sebesta.dastlauncher.core.designsystem.wallpaper

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import dev.sebesta.dastlauncher.core.designsystem.theme.GLANCE_CLOCK_MUTED_ALPHA

internal const val MIN_TEXT_CONTRAST = 4.5f

/** WCAG's minimum for large text, which the clock and the date are: 3:1. */
internal const val MIN_LARGE_TEXT_CONTRAST = 3f

private val LightText = Color(0xFFFFFFFF)
private val LightTextVariant = LightText.copy(alpha = 0.86f)
private val DarkText = Color(0xFF141414)
private val DarkTextVariant = DarkText.copy(alpha = 0.80f)

// White text keeps 4.5:1 over this scrim even on a pure white wallpaper.
private const val FIXED_SCRIM_ALPHA = 0.6f
private const val SCRIM_ALPHA_STEPS = 20

// Subtle enough to read as shading, strong enough to carry the status-bar icons over a bright sky.
private const val TOP_SCRIM_ALPHA = 0.32f

// The muted ink may rise this far over a mid-tone wallpaper; past it, it would read as the main ink.
private const val MAX_MUTED_ALPHA = 0.86f
private const val MUTED_ALPHA_STEPS = 16

// A reported colour this far from the ink needs no header scrim: AAA, half again the 4.5:1 small text needs.
private const val HEADER_SAFE_CONTRAST = 7f
private const val HEADER_SCRIM_STEPS = 100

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
            onWallpaperMuted = LightPair.text.copy(alpha = GLANCE_CLOCK_MUTED_ALPHA),
            scrim = LightPair.scrimBase.copy(alpha = FIXED_SCRIM_ALPHA),
            topScrim = LightPair.scrimBase.copy(alpha = TOP_SCRIM_ALPHA),
            headerScrim = LightPair.headerScrim(GLANCE_CLOCK_MUTED_ALPHA, dim),
            shadow = onWallpaperShadow(LightPair.scrimBase, density),
            container = onWallpaperContainer(LightPair.scrimBase),
        )
    }
    val backgrounds = dimmedBackgrounds(hint, dim)
    val preferred = if (hint.supportsDarkText) listOf(DarkPair, LightPair) else listOf(LightPair, DarkPair)
    val pair = preferred.maxBy { it.worstContrast(backgrounds) }
    val mutedAlpha = pair.mutedAlphaFor(backgrounds)
    return OnWallpaperColors(
        onWallpaper = pair.text,
        onWallpaperVariant = pair.variant,
        onWallpaperMuted = pair.text.copy(alpha = mutedAlpha),
        scrim = pair.scrimBase.copy(alpha = pair.scrimAlphaFor(backgrounds)),
        topScrim = pair.scrimBase.copy(alpha = TOP_SCRIM_ALPHA),
        headerScrim = if (backgrounds.all { pair.clearlyReadsOn(it) }) {
            Color.Transparent
        } else {
            pair.headerScrim(mutedAlpha, dim)
        },
        shadow = onWallpaperShadow(pair.scrimBase, density),
        container = onWallpaperContainer(pair.scrimBase),
    )
}

/**
 * The wallpaper's colours as they show through a black overlay of [dim]: the overlay is composited in the encoded
 * sRGB space the screen draws in. An Oklab interpolation toward black darkened them far more than the drawn dim
 * does, so mid-tone wallpapers got white text that measured 2.35:1 on a device (night lane, bug 8).
 */
internal fun dimmedBackgrounds(hint: WallpaperHint, dim: Float): List<Color> {
    val overlay = Color.Black.copy(alpha = dim.coerceIn(0f, 1f))
    return hint.colors.map { overlay.compositeOver(it) }
}

/**
 * Whether this pair reads on [background] with a wide margin: the reported colours are averages over the whole
 * wallpaper, so one that only just passes can stand for lighter (or darker) pixels right behind the header.
 */
private fun TextPair.clearlyReadsOn(background: Color): Boolean = contrast(text, background) >= HEADER_SAFE_CONTRAST

/**
 * The header scrim for a wallpaper whose colours do not all read with a wide margin. The system reports a wallpaper's
 * colours but not where they are, and the app does not read the wallpaper's pixels (doing so needs a storage
 * permission a launcher does not hold, and would decode the user's image), so the scrim assumes the worst pixel behind
 * the header: white under light text, black under dark text. Over it, through the [dim] home draws, the clock and its
 * muted tone keep 3:1 and the date and the header's small text 4.5:1 (night lane, bug 8).
 */
private fun TextPair.headerScrim(mutedAlpha: Float, dim: Float): Color {
    val worst = Color.Black.copy(alpha = dim.coerceIn(0f, 1f)).compositeOver(scrimBase.opposite())
    val alpha = (0..HEADER_SCRIM_STEPS)
        .map { step -> step.toFloat() / HEADER_SCRIM_STEPS }
        .firstOrNull { alpha -> readsInHeader(scrimBase.copy(alpha = alpha).compositeOver(worst), mutedAlpha) }
        ?: 1f
    return scrimBase.copy(alpha = alpha)
}

/** Whether the header's inks all read over [background]: small text at 4.5:1, the clock's muted tone at 3:1. */
internal fun readsInHeader(text: Color, variant: Color, muted: Color, background: Color): Boolean =
    contrast(text, background) >= MIN_TEXT_CONTRAST &&
        contrast(variant, background) >= MIN_TEXT_CONTRAST &&
        contrast(muted, background) >= MIN_LARGE_TEXT_CONTRAST

private fun TextPair.readsInHeader(background: Color, mutedAlpha: Float): Boolean =
    readsInHeader(text, variant, text.copy(alpha = mutedAlpha), background)

private fun Color.opposite(): Color = if (this == Color.Black) Color.White else Color.Black

/** The lowest muted alpha from the clock's own that keeps large text at 3:1 on every background, capped. */
private fun TextPair.mutedAlphaFor(backgrounds: List<Color>): Float = (0..MUTED_ALPHA_STEPS)
    .map { step -> GLANCE_CLOCK_MUTED_ALPHA + (MAX_MUTED_ALPHA - GLANCE_CLOCK_MUTED_ALPHA) * step / MUTED_ALPHA_STEPS }
    .firstOrNull { alpha ->
        backgrounds.all { contrast(text.copy(alpha = alpha), it) >= MIN_LARGE_TEXT_CONTRAST }
    } ?: MAX_MUTED_ALPHA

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
