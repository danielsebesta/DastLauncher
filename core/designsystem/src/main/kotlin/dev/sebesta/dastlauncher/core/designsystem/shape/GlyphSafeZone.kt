package dev.sebesta.dastlauncher.core.designsystem.shape

import kotlin.math.sqrt

data class GlyphSafeZone(val box: Float, val circle: Float) {
    companion object {
        val Unbounded = GlyphSafeZone(box = 1f, circle = sqrt(2f))
    }
}

fun AppIconShape.glyphSafeZone(): GlyphSafeZone {
    val box = glyphSafeZoneFraction()
    val circle = when (this) {
        AppIconShape.Square, AppIconShape.RoundedSquare, AppIconShape.Squircle -> box * sqrt(2f)
        else -> innerDiameterFraction() * NOTCH_MARGIN
    }
    return GlyphSafeZone(box, circle)
}

private const val NOTCH_MARGIN = 0.9f
