package dev.sebesta.dastlauncher.feature.home.rail

import kotlin.math.exp

/** The bow the glyphs make around the finger. Glyphs move; they are never scaled. */
internal object RailWave {
    const val SIGMA_IN_PITCHES = 1.5f
    const val REST_OPACITY = 0.72f

    /** 1 at the finger, falling to under 1 % at five slots away. */
    fun weight(distance: Float, pitch: Float): Float {
        val sigma = SIGMA_IN_PITCHES * pitch
        return exp(-(distance * distance) / (2f * sigma * sigma))
    }

    fun opacity(weight: Float): Float = REST_OPACITY + (1f - REST_OPACITY) * weight
}
