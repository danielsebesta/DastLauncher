package dev.sebesta.dastlauncher.core.designsystem.wallpaper

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import dev.sebesta.dastlauncher.core.designsystem.theme.GLANCE_CLOCK_MUTED_ALPHA

internal const val MIN_TEXT_CONTRAST = 4.5f

internal const val MIN_LARGE_TEXT_CONTRAST = 3f

private val LightText = Color(0xFFFFFFFF)
private val LightTextVariant = LightText.copy(alpha = 0.86f)
private val DarkText = Color(0xFF141414)
private val DarkTextVariant = DarkText.copy(alpha = 0.80f)

private const val MIN_BLACK_CONTRAST_OF_HINTED_AREAS = 5.5f
private val DarkestHintedPicture = Color(0xFFDADADA)

private const val FIXED_SCRIM_ALPHA = 0.6f
private const val SCRIM_ALPHA_STEPS = 20

private const val TOP_SCRIM_ALPHA = 0.32f

private const val MAX_MUTED_ALPHA = 0.86f
private const val MUTED_ALPHA_STEPS = 16

private data class TextPair(val text: Color, val variant: Color, val scrimBase: Color)

private val LightPair = TextPair(LightText, LightTextVariant, scrimBase = Color.Black)
private val DarkPair = TextPair(DarkText, DarkTextVariant, scrimBase = Color.White)

internal fun resolveOnWallpaperColors(hint: WallpaperHint, dim: Float, density: Float = 1f): OnWallpaperColors {
    if (hint.colors.isEmpty()) {
        return OnWallpaperColors(
            onWallpaper = LightPair.text,
            onWallpaperVariant = LightPair.variant,
            onWallpaperMuted = LightPair.text.copy(alpha = GLANCE_CLOCK_MUTED_ALPHA),
            scrim = LightPair.scrimBase.copy(alpha = FIXED_SCRIM_ALPHA),
            topScrim = LightPair.scrimBase.copy(alpha = TOP_SCRIM_ALPHA),
            shadow = onWallpaperShadow(LightPair.scrimBase, density),
            container = onWallpaperContainer(LightPair.scrimBase),
        )
    }
    val backgrounds = dimmedBackgrounds(hint, dim)
    val pair = hint.textPairOver(backgrounds)
    val mutedAlpha = pair.mutedAlphaFor(backgrounds)
    return OnWallpaperColors(
        onWallpaper = pair.text,
        onWallpaperVariant = pair.variant,
        onWallpaperMuted = pair.text.copy(alpha = mutedAlpha),
        scrim = pair.scrimBase.copy(alpha = pair.scrimAlphaFor(backgrounds)),
        topScrim = pair.scrimBase.copy(alpha = TOP_SCRIM_ALPHA),
        shadow = onWallpaperShadow(pair.scrimBase, density),
        container = onWallpaperContainer(pair.scrimBase),
    )
}

internal fun dimmedBackgrounds(hint: WallpaperHint, dim: Float): List<Color> {
    val overlay = Color.Black.copy(alpha = dim.coerceIn(0f, 1f))
    return hint.colorsOfTheWholePicture().map { overlay.compositeOver(it) }
}

private fun WallpaperHint.colorsOfTheWholePicture(): List<Color> {
    if (!supportsDarkText || colors.isEmpty()) return colors
    return colors
        .filter { contrast(Color.Black, it) >= MIN_BLACK_CONTRAST_OF_HINTED_AREAS }
        .ifEmpty { listOf(DarkestHintedPicture) }
}

private fun WallpaperHint.textPairOver(backgrounds: List<Color>): TextPair {
    if (!supportsDarkText) return LightPair
    return listOf(DarkPair, LightPair).maxBy { it.worstContrast(backgrounds) }
}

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

internal fun contrast(foreground: Color, background: Color): Float =
    luminanceContrastRatio(
        foreground.compositeOver(background).luminance().toDouble(),
        background.luminance().toDouble(),
    ).toFloat()
