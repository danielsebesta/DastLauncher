package dev.sebesta.dastlauncher.data.icons

import kotlin.math.hypot
import kotlin.math.max

internal object AdaptiveForegroundFit {
    private const val OPAQUE = 0.5f
    private const val PLATE_COVERAGE = 0.85f
    private const val MARGIN = 0.94f
    private const val MIN_SCALE = 0.75f
    private const val HALF = 0.5f

    fun scale(alpha: FloatArray, size: Int, innerDiameter: Float): Float {
        if (size <= 0 || alpha.size != size * size) return 1f
        val centre = size * HALF
        var reach = 0f
        var opaque = 0
        for (index in alpha.indices) {
            if (alpha[index] <= OPAQUE) continue
            opaque++
            val x = index % size + HALF
            val y = index / size + HALF
            reach = max(reach, hypot(x - centre, y - centre))
        }
        if (opaque == 0 || opaque >= alpha.size * PLATE_COVERAGE) return 1f
        val allowed = centre * innerDiameter.coerceIn(0f, 1f) * MARGIN
        return (allowed / reach).coerceIn(MIN_SCALE, 1f)
    }
}
