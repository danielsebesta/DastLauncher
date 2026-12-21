package dev.sebesta.dastlauncher.data.icons.conversion

import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

internal object GlyphNormalizer {
    const val TARGET_FRACTION = 0.56f

    private const val ALPHA_THRESHOLD = 0.1f
    private const val COVERED_THRESHOLD = 0.5f

    private const val MAX_UPSCALE = 3f
    private const val MIN_CORRECTION = 0.8f
    private const val MAX_CORRECTION = 1.2f
    private const val REFERENCE_FILL = 0.45f
    private const val FILL_FLOOR = 0.05f

    data class Measure(
        val left: Int,
        val top: Int,
        val right: Int,
        val bottom: Int,
        val coverage: Float,
        val boxCoverage: Float,
    ) {
        val boxWidth: Int get() = right - left + 1
        val boxHeight: Int get() = bottom - top + 1
        val isEmpty: Boolean get() = right < left || bottom < top
    }

    fun measure(alpha: FloatArray, width: Int, height: Int): Measure {
        var left = width
        var top = height
        var right = -1
        var bottom = -1
        var covered = 0
        for (y in 0 until height) {
            for (x in 0 until width) {
                val value = alpha[y * width + x]
                if (value > COVERED_THRESHOLD) covered++
                if (value > ALPHA_THRESHOLD) {
                    left = min(left, x)
                    top = min(top, y)
                    right = max(right, x)
                    bottom = max(bottom, y)
                }
            }
        }
        if (right < left || bottom < top) return Measure(0, 0, -1, -1, 0f, 0f)
        var boxCovered = 0
        for (y in top..bottom) {
            for (x in left..right) {
                if (alpha[y * width + x] > COVERED_THRESHOLD) boxCovered++
            }
        }
        val boxArea = (right - left + 1) * (bottom - top + 1)
        return Measure(
            left = left,
            top = top,
            right = right,
            bottom = bottom,
            coverage = if (alpha.isEmpty()) 0f else covered.toFloat() / alpha.size,
            boxCoverage = if (boxArea == 0) 0f else boxCovered.toFloat() / boxArea,
        )
    }

    fun scaleFor(
        measure: Measure,
        tileSize: Int,
        glyphScalePercent: Int = IconConversion.DEFAULT_GLYPH_SCALE_PERCENT,
        safeZoneFraction: Float = 1f,
    ): Float {
        if (measure.isEmpty || tileSize <= 0) return 1f
        val boxSide = max(measure.boxWidth, measure.boxHeight).toFloat()
        val correction = sqrt(REFERENCE_FILL / max(measure.boxCoverage, FILL_FLOOR))
            .coerceIn(MIN_CORRECTION, MAX_CORRECTION)
        val handScale = glyphScalePercent.coerceIn(
            IconConversion.MIN_GLYPH_SCALE_PERCENT,
            IconConversion.MAX_GLYPH_SCALE_PERCENT,
        ) / 100f
        val wanted = tileSize * TARGET_FRACTION * handScale * correction / boxSide
        val safeCap = tileSize * safeZoneFraction.coerceIn(0f, 1f) / boxSide
        return min(min(wanted, safeCap), MAX_UPSCALE)
    }

    fun normalize(
        alpha: FloatArray,
        width: Int,
        height: Int,
        glyphScalePercent: Int = IconConversion.DEFAULT_GLYPH_SCALE_PERCENT,
        safeZoneFraction: Float = 1f,
    ): FloatArray {
        val measure = measure(alpha, width, height)
        if (measure.isEmpty) return alpha.copyOf()
        val scale = scaleFor(measure, min(width, height), glyphScalePercent, safeZoneFraction)
        val scaledWidth = max(1, (measure.boxWidth * scale).toInt())
        val scaledHeight = max(1, (measure.boxHeight * scale).toInt())
        val offsetX = (width - scaledWidth) / 2
        val offsetY = (height - scaledHeight) / 2
        val result = FloatArray(alpha.size)
        for (y in 0 until scaledHeight) {
            for (x in 0 until scaledWidth) {
                val sourceX = measure.left + (x + 0.5f) / scale - 0.5f
                val sourceY = measure.top + (y + 0.5f) / scale - 0.5f
                val targetX = offsetX + x
                val targetY = offsetY + y
                if (targetX in 0 until width && targetY in 0 until height) {
                    result[targetY * width + targetX] = sample(alpha, width, height, sourceX, sourceY)
                }
            }
        }
        return result
    }

    fun dilate(alpha: FloatArray, width: Int, height: Int, radius: Int): FloatArray {
        if (radius <= 0) return alpha.copyOf()
        val result = FloatArray(alpha.size)
        for (y in 0 until height) {
            for (x in 0 until width) {
                result[y * width + x] = dilatedAt(alpha, width, height, x, y, radius)
            }
        }
        return result
    }

    private fun dilatedAt(
        alpha: FloatArray,
        width: Int,
        height: Int,
        x: Int,
        y: Int,
        radius: Int,
    ): Float {
        var best = 0f
        for (dy in -radius..radius) {
            for (dx in -radius..radius) {
                val nx = x + dx
                val ny = y + dy
                val distance = sqrt((dx * dx + dy * dy).toFloat())
                if (nx in 0 until width && ny in 0 until height && distance <= radius) {
                    val falloff = if (distance <= radius - 1) 1f else radius - distance
                    best = max(best, alpha[ny * width + nx] * falloff.coerceIn(0f, 1f))
                }
            }
        }
        return best
    }

    private fun sample(alpha: FloatArray, width: Int, height: Int, x: Float, y: Float): Float {
        val x0 = x.toInt().coerceIn(0, width - 1)
        val y0 = y.toInt().coerceIn(0, height - 1)
        val x1 = min(x0 + 1, width - 1)
        val y1 = min(y0 + 1, height - 1)
        val fx = (x - x0).coerceIn(0f, 1f)
        val fy = (y - y0).coerceIn(0f, 1f)
        val top = alpha[y0 * width + x0] * (1f - fx) + alpha[y0 * width + x1] * fx
        val bottom = alpha[y1 * width + x0] * (1f - fx) + alpha[y1 * width + x1] * fx
        return top * (1f - fy) + bottom * fy
    }
}
