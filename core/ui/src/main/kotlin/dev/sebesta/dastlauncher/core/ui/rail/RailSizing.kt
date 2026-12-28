package dev.sebesta.dastlauncher.core.ui.rail

import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.core.model.RailLook
import kotlin.math.max

val RailLook.glyphScale: Float
    get() = letterSp / RailTokens.GlyphFontSize.value

val RailLook.extraTouchWidth: Dp
    get() = (RailTokens.TouchWidthPerLetterSp * (letterSp - RailTokens.GlyphFontSize.value))
        .coerceIn(0.dp, RailTokens.MaxExtraTouchWidth)

fun Density.closestRailPitch(look: RailLook): Float = max(
    RailTokens.MinPitch.toPx(),
    railFontPx(look = look) * RailTokens.GLYPH_CAP_SHARE / RailTokens.GLYPH_PITCH_FILL,
)
