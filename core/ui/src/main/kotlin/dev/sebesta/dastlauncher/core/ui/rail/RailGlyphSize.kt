package dev.sebesta.dastlauncher.core.ui.rail

import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import kotlin.math.min

fun Density.railGlyphHeight(pitch: Float = Float.POSITIVE_INFINITY): Float = maxOf(
    railFontPx(pitch) * RailTokens.GLYPH_CAP_SHARE,
    railSymbolPx(RailTokens.StarGlyphSize, pitch),
    railSymbolPx(RailTokens.GearGlyphSize, pitch),
)

fun Density.railSymbolPx(size: Dp, pitch: Float): Float =
    min(size.toPx(), pitch * RailTokens.SYMBOL_PITCH_FILL)

fun Density.railFontPx(pitch: Float = Float.POSITIVE_INFINITY): Float = min(
    RailTokens.GlyphFontSize.value * min(fontScale, RailTokens.MAX_GLYPH_FONT_SCALE) * density,
    pitch * RailTokens.GLYPH_PITCH_FILL / RailTokens.GLYPH_CAP_SHARE,
)
