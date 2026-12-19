package dev.sebesta.dastlauncher.data.icons.conversion

import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

/**
 * Puts every themed glyph at the same optical size in its tile, whatever size it was drawn or extracted at.
 *
 * The tight bounding box of the alpha mask is measured together with how much of that box the glyph
 * actually covers. A solid block and a thin ring can share a bounding box yet read at very different
 * sizes, so the target is an optical size: the box side weighted by coverage, scaled so the result spans
 * [TARGET_FRACTION] of the tile. Dense glyphs end a little smaller than their box alone would make them,
 * sparse ones a little larger, and the correction is clamped so it can never dominate the box measure.
 *
 * The result is also capped by the shape's safe zone ([safeZoneFraction] of the tile, from the design
 * system): a glyph a person enlarged by hand stops at the zone instead of being clipped by a circle or a
 * cookie scallop. Upscaling is capped too, so a tiny extracted detail is not blown up into mush.
 *
 * Pure alpha-mask work on a small buffer, no Android types, so it is unit-testable on synthetic glyphs.
 */
internal object GlyphNormalizer {
    /** The share of the tile a normalised glyph's optical size spans. */
    const val TARGET_FRACTION = 0.60f

    private const val ALPHA_THRESHOLD = 0.1f
    private const val COVERED_THRESHOLD = 0.5f

    // A small extracted logo still reaches the optical target; past 3x the working bitmap has no
    // detail left to give and the glyph would only get softer, not bigger in any useful way.
    private const val MAX_UPSCALE = 3f
    private const val MIN_CORRECTION = 0.92f
    private const val MAX_CORRECTION = 1.12f

    /** What was measured in one alpha mask. [coverage] is over the whole tile, [boxCoverage] over the box. */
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

    /** Measures the tight box and coverage of [alpha], or an empty measure when nothing is drawn. */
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

    /**
     * The scale that takes [measure] to the optical target in a tile of [tileSize] pixels.
     *
     * [glyphScalePercent] is the per-icon size setting: 100 is the automatic size, and a hand-set value
     * multiplies it before the safe-zone cap, so the cap still wins over the hand. [safeZoneFraction] is
     * the shape's cap as a share of the tile; pass 1 to disable it.
     */
    fun scaleFor(
        measure: Measure,
        tileSize: Int,
        glyphScalePercent: Int = IconConversion.DEFAULT_GLYPH_SCALE_PERCENT,
        safeZoneFraction: Float = 1f,
    ): Float {
        if (measure.isEmpty || tileSize <= 0) return 1f
        val boxSide = max(measure.boxWidth, measure.boxHeight).toFloat()
        // Coverage correction: a sparse glyph (thin strokes, a ring) reads smaller than its box, a solid
        // one reads at full box size. sqrt keeps the correction gentle across the coverage range.
        val correction = (MIN_CORRECTION + (MAX_CORRECTION - MIN_CORRECTION) * (1f - sqrt(measure.boxCoverage)))
            .coerceIn(MIN_CORRECTION, MAX_CORRECTION)
        val handScale = glyphScalePercent.coerceIn(
            IconConversion.MIN_GLYPH_SCALE_PERCENT,
            IconConversion.MAX_GLYPH_SCALE_PERCENT,
        ) / 100f
        val wanted = tileSize * TARGET_FRACTION * handScale * correction / boxSide
        val safeCap = tileSize * safeZoneFraction.coerceIn(0f, 1f) / boxSide
        return min(min(wanted, safeCap), MAX_UPSCALE)
    }

    /**
     * [alpha] resampled so its glyph sits centred at the optical target size. An empty mask, or one
     * already at the target, comes back as a copy at the same size; the buffer size never changes.
     */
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

    /**
     * [alpha] thickened by dilation: every pixel takes the strongest alpha within [radius] pixels, with a
     * soft falloff so the edge stays anti-aliased. Radius 0 returns a copy. This is the per-icon outline
     * setting; it runs before normalisation so the thicker glyph is still measured at its final size.
     */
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
