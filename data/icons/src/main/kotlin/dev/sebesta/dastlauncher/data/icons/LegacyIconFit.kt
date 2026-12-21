package dev.sebesta.dastlauncher.data.icons

import dev.sebesta.dastlauncher.data.icons.conversion.GlyphNormalizer
import kotlin.math.max
import kotlin.math.sqrt

internal data class LegacyIconFit(val scale: Float, val centreX: Float, val centreY: Float) {
    companion object {
        private const val MIN_CORRECTION = 0.88f
        private const val MAX_SCALE = 2.5f
        private const val REFERENCE_FILL = 0.78f
        private const val FILL_FLOOR = 0.05f
        private const val HALF = 0.5f

        val Unchanged = LegacyIconFit(scale = 1f, centreX = Float.NaN, centreY = Float.NaN)

        fun of(alpha: FloatArray, width: Int, height: Int): LegacyIconFit {
            val measure = GlyphNormalizer.measure(alpha, width, height)
            if (measure.isEmpty) return Unchanged
            val boxSide = max(measure.boxWidth, measure.boxHeight).toFloat()
            val correction = sqrt(REFERENCE_FILL / max(measure.boxCoverage, FILL_FLOOR)).coerceIn(MIN_CORRECTION, 1f)
            val scale = (max(width, height) / boxSide * correction).coerceAtMost(MAX_SCALE)
            return LegacyIconFit(
                scale = scale,
                centreX = (measure.left + measure.right + 1) * HALF,
                centreY = (measure.top + measure.bottom + 1) * HALF,
            )
        }
    }
}
