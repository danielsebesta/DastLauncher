package dev.sebesta.dastlauncher.data.icons.conversion

import dev.sebesta.dastlauncher.core.designsystem.shape.GlyphSafeZone
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

internal object GlyphNormalizer {
    const val THIN_TARGET = 0.58f
    const val DENSE_TARGET = 0.53f

    private const val THIN_COVERAGE = 0.35f
    private const val DENSE_COVERAGE = 0.75f
    private const val PIXEL_CENTRE = 0.5f
    private const val ALPHA_THRESHOLD = 0.1f
    private const val COVERED_THRESHOLD = 0.5f

    private const val MAX_UPSCALE = 3f

    private const val OUTLINE_REACH = 2f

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
        ink: GlyphInk,
        tileSize: Int,
        glyphScalePercent: Int = IconConversion.DEFAULT_GLYPH_SCALE_PERCENT,
        safeZone: GlyphSafeZone = GlyphSafeZone.Unbounded,
    ): Float {
        if (tileSize <= 0) return 1f
        val density = ((ink.boxCoverage - THIN_COVERAGE) / (DENSE_COVERAGE - THIN_COVERAGE)).coerceIn(0f, 1f)
        val target = THIN_TARGET + (DENSE_TARGET - THIN_TARGET) * density
        val handScale = glyphScalePercent.coerceIn(
            IconConversion.MIN_GLYPH_SCALE_PERCENT,
            IconConversion.MAX_GLYPH_SCALE_PERCENT,
        ) / 100f
        val wanted = tileSize * target * handScale / ink.boxSide
        val boxCap = tileSize * safeZone.box / ink.boxSide
        val circleCap = tileSize * safeZone.circle / 2f / ink.reach
        return minOf(wanted, boxCap, circleCap, MAX_UPSCALE)
    }

    fun normalize(
        alpha: FloatArray,
        width: Int,
        height: Int,
        glyphScalePercent: Int = IconConversion.DEFAULT_GLYPH_SCALE_PERCENT,
        safeZone: GlyphSafeZone = GlyphSafeZone.Unbounded,
    ): FloatArray {
        val ink = GlyphInk.of(alpha, width, height) ?: return FloatArray(alpha.size)
        val scale = scaleFor(ink, min(width, height), glyphScalePercent, safeZone)
        val kept = ink.withoutLeftovers(alpha, width)
        return FloatArray(alpha.size) { index ->
            val x = ink.centreX + (index % width + PIXEL_CENTRE - width / 2f) / scale - PIXEL_CENTRE
            val y = ink.centreY + (index / width + PIXEL_CENTRE - height / 2f) / scale - PIXEL_CENTRE
            sample(kept, width, height, x, y)
        }
    }

    fun outlined(alpha: FloatArray, width: Int, height: Int, outlinePercent: Int): FloatArray {
        val share = outlinePercent.coerceIn(0, IconConversion.MAX_OUTLINE_PERCENT).toFloat() /
            IconConversion.MAX_OUTLINE_PERCENT
        return if (share > 0f) dilate(alpha, width, height, OUTLINE_REACH * share) else alpha
    }

    fun dilate(alpha: FloatArray, width: Int, height: Int, radius: Float): FloatArray {
        if (radius <= 0f) return alpha.copyOf()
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
        radius: Float,
    ): Float {
        var best = 0f
        val span = ceil(radius).toInt()
        for (dy in -span..span) {
            for (dx in -span..span) {
                val nx = x + dx
                val ny = y + dy
                if (nx in 0 until width && ny in 0 until height) {
                    val distance = sqrt((dx * dx + dy * dy).toFloat())
                    val reached = (radius + 1f - distance).coerceIn(0f, 1f)
                    best = max(best, alpha[ny * width + nx] * reached)
                }
            }
        }
        return best
    }

    private fun sample(alpha: FloatArray, width: Int, height: Int, x: Float, y: Float): Float {
        fun at(column: Int, row: Int): Float =
            if (column in 0 until width && row in 0 until height) alpha[row * width + column] else 0f
        val x0 = floor(x).toInt()
        val y0 = floor(y).toInt()
        val fx = x - x0
        val fy = y - y0
        val top = at(x0, y0) * (1f - fx) + at(x0 + 1, y0) * fx
        val bottom = at(x0, y0 + 1) * (1f - fx) + at(x0 + 1, y0 + 1) * fx
        return top * (1f - fy) + bottom * fy
    }
}
