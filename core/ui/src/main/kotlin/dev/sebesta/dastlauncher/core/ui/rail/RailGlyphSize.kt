package dev.sebesta.dastlauncher.core.ui.rail

import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import dev.sebesta.dastlauncher.core.model.RailSize
import kotlin.math.min

fun Density.railGlyphHeight(pitch: Float = Float.POSITIVE_INFINITY, size: RailSize = RailSize.Default): Float = maxOf(
    railFontPx(pitch, size) * RailTokens.GLYPH_CAP_SHARE,
    railSymbolPx(RailTokens.StarGlyphSize * size.glyphScale, pitch),
    railSymbolPx(RailTokens.GearGlyphSize * size.glyphScale, pitch),
)

fun Density.railSymbolPx(size: Dp, pitch: Float): Float =
    min(size.toPx(), pitch * RailTokens.SYMBOL_PITCH_FILL)

fun Density.railFontPx(pitch: Float = Float.POSITIVE_INFINITY, size: RailSize = RailSize.Default): Float = min(
    RailTokens.GlyphFontSize.value * size.glyphScale * min(fontScale, RailTokens.MAX_GLYPH_FONT_SCALE) * density,
    pitch * RailTokens.GLYPH_PITCH_FILL / RailTokens.GLYPH_CAP_SHARE,
)
