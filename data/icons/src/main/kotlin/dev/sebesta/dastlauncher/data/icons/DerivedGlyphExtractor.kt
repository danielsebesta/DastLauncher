package dev.sebesta.dastlauncher.data.icons

import dev.sebesta.dastlauncher.core.designsystem.shape.GlyphSafeZone
import dev.sebesta.dastlauncher.data.icons.conversion.GlyphNormalizer
import dev.sebesta.dastlauncher.data.icons.conversion.GlyphPolarity
import dev.sebesta.dastlauncher.data.icons.conversion.IconConversion
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sqrt

private const val CHANNEL_MAX = 255f
private const val BORDER_BAND_FRACTION = 0.12f
private const val OPAQUE_ALPHA = 0.85f
private const val TRANSPARENT_BORDER_RATIO = 0.75f
private const val CLEAN_VARIANCE = 0.04f
private const val DETAILED_VARIANCE = 0.09f
private const val DETAIL_FLOOR = 0.45f
private const val RING_DEPTH = 3
private const val BASE_TOLERANCE = 0.13f
private const val LOCAL_STEP = 0.035f
private const val HEALTHY_COVERAGE_MAX = 0.55f
private const val INVERTED_COVERAGE_MIN = 0.12f
private const val INVERTED_COVERAGE_MAX = 0.45f
private const val ALPHA_EPSILON = 0.04f
private const val USABLE_COVERAGE_MIN = 0.025f
private const val HAZE_MAX = 0.6f
private const val LIFTED_COVERAGE_MIN = 0.045f
private const val USABLE_COVERAGE_MAX = 0.92f
private const val USABLE_BOX_FILL_MAX = 0.82f
private const val OUTLINE_RADIUS_MAX = 3
private const val ALPHA_SHIFT = 24
private const val WHITE_RGB = 0x00FFFFFF
private const val COVERAGE_THRESHOLD = 0.5f
private const val BORDER_TRANSPARENT_ALPHA = 0.1f
private const val PLATE_TOLERANCE_FACTOR = 2.2f
private const val PLATE_FADE_LOW = 0.55f
private const val PLATE_FADE_HIGH = 1.7f
private const val EDGE_SIGNAL_LOW = 0.025f
private const val EDGE_SIGNAL_HIGH = 0.14f
private const val NEIGHBOUR_FALLOFF = 0.75f
private const val CLUSTER_ITERATIONS = 6
private const val CLUSTER_MERGE_DISTANCE = 0.05f
private const val VARIANCE_MIN_PIXELS = 16
private const val ALPHA_CHANNEL_MASK = 0xFF
private const val SMOOTHSTEP_FACTOR = 3f
private const val SRGB_LINEAR_THRESHOLD = 0.04045f
private const val SRGB_LINEAR_DIVISOR = 12.92f
private const val SRGB_GAMMA_OFFSET = 0.055f
private const val SRGB_GAMMA_DIVISOR = 1.055f
private const val SRGB_GAMMA_EXPONENT = 2.4f
private const val CONTRAST_TOLERANCE_GAIN = 0.35f
private const val PLANAR_FIT_MAX_RESIDUAL = 0.025f
private const val PLANAR_MIN_SAMPLES = 12
private const val PEEL_MIN_INSET = 2
private const val PEEL_COVERAGE_MIN = 0.08f
private const val DETERMINANT_EPSILON = 1e-9
private const val TWO_TONE_RETRY_COVERAGE = 0.05f
private const val PLATE_SPAN_MIN = 1.25f
private const val PLATE_FILL_MIN = 0.78f
private const val PLATE_RIM_VARIANCE_MAX = 0.03
private const val PLATE_RIM_INSET_DIVISOR = 12

internal data class GlyphExtractionOptions(
    val contrast: Float = 0f,
    val backgroundTolerancePercent: Int = IconConversion.DEFAULT_TOLERANCE_PERCENT,
    val polarity: GlyphPolarity = GlyphPolarity.Automatic,
    val outlinePercent: Int = 0,
    val glyphScalePercent: Int = IconConversion.DEFAULT_GLYPH_SCALE_PERCENT,
    val safeZone: GlyphSafeZone = GlyphSafeZone.Unbounded,
) {
    companion object {
        fun from(conversion: IconConversion, contrastPercent: Int, safeZone: GlyphSafeZone) =
            GlyphExtractionOptions(
                contrast = contrastPercent.coerceIn(0, IconConversion.MAX_CONTRAST_PERCENT).toFloat() /
                    IconConversion.MAX_CONTRAST_PERCENT,
                backgroundTolerancePercent = conversion.backgroundTolerancePercent,
                polarity = conversion.polarity,
                outlinePercent = conversion.outlinePercent,
                glyphScalePercent = conversion.glyphScalePercent,
                safeZone = safeZone,
            )
    }
}

@Suppress("TooManyFunctions", "CyclomaticComplexMethod", "ComplexCondition", "NestedBlockDepth")
internal object DerivedGlyphExtractor {
    fun fromForeground(pixels: IntArray, width: Int, height: Int): FloatArray? =
        fromForeground(pixels, width, height, GlyphExtractionOptions())

    fun fromForeground(
        pixels: IntArray,
        width: Int,
        height: Int,
        options: GlyphExtractionOptions,
    ): FloatArray? {
        if (!hasTransparentBorder(pixels, width, height)) return null
        val alpha = FloatArray(pixels.size) { alphaOf(pixels[it]) }
        val variance = colourVariance(pixels)
        if (variance <= CLEAN_VARIANCE) return finish(alpha, width, height, options)
        val detailWeight = smoothstep(CLEAN_VARIANCE, DETAILED_VARIANCE, variance)
        val fill = dominantColour(pixels)
        val lab = labOf(pixels)
        val blurred = blurredLuma(lab, width, height)
        for (index in pixels.indices) {
            if (alpha[index] <= ALPHA_EPSILON) continue
            val distance = distance(lab[index], fill)
            val highPass = abs(lab[index].l - blurred[index])
            val detail = smoothstep(0.03f, 0.18f, distance + highPass)
            val graded = DETAIL_FLOOR + (1f - DETAIL_FLOOR) * detail
            alpha[index] *= 1f - detailWeight + detailWeight * graded
        }
        return finish(alpha, width, height, options)
    }

    fun fromPlatedForeground(
        pixels: IntArray,
        width: Int,
        height: Int,
        options: GlyphExtractionOptions = GlyphExtractionOptions(),
    ): FloatArray? {
        val bounds = opaqueBounds(pixels, width, height) ?: return null
        if (!isPlate(pixels, width, bounds)) return null
        val toleranceScale = 0.5f + options.backgroundTolerancePercent.coerceIn(0, 100) / 100f
        val logo = removeBackground(pixels, width, height, bounds, BASE_TOLERANCE * toleranceScale, dominantOnly = true)
        return logo.takeIf { isUsable(it, width, height) }?.let { finish(it, width, height, options) }
    }

    fun fromLegacy(pixels: IntArray, width: Int, height: Int, contrast: Float = 0f): FloatArray =
        fromLegacy(pixels, width, height, GlyphExtractionOptions(contrast = contrast))

    fun fromLegacy(
        pixels: IntArray,
        width: Int,
        height: Int,
        options: GlyphExtractionOptions,
    ): FloatArray {
        val ownAlpha = FloatArray(pixels.size) { alphaOf(pixels[it]) }
        val bounds = opaqueBounds(pixels, width, height) ?: return FloatArray(pixels.size)
        val toleranceScale = 0.5f + options.backgroundTolerancePercent.coerceIn(0, 100) / 100f
        val tolerance = BASE_TOLERANCE * toleranceScale *
            (1f + CONTRAST_TOLERANCE_GAIN * options.contrast.coerceIn(0f, 1f))
        if (options.polarity == GlyphPolarity.Automatic && hasTransparentBorder(pixels, width, height)) {
            val ownIsPlate = GlyphNormalizer.measure(ownAlpha, width, height).boxCoverage > USABLE_BOX_FILL_MAX
            val onPlate = if (ownIsPlate) removeBackground(pixels, width, height, bounds, tolerance) else null
            val glyph = onPlate?.takeIf { isUsable(it, width, height) } ?: ownAlpha
            return finish(glyph, width, height, options)
        }
        var alpha = removeBackground(pixels, width, height, bounds, tolerance)
        if (coverage(alpha, bounds, width) < TWO_TONE_RETRY_COVERAGE) {
            val dominant = removeBackground(pixels, width, height, bounds, tolerance, dominantOnly = true)
            if (coverage(dominant, bounds, width) > coverage(alpha, bounds, width)) alpha = dominant
        }
        if (options.polarity == GlyphPolarity.Inverted) {
            alpha = inverted(alpha, pixels, bounds, width)
            return finish(alpha, width, height, options)
        }
        if (coverage(alpha, bounds, width) > HEALTHY_COVERAGE_MAX) {
            val stronger = removeBackground(pixels, width, height, bounds, tolerance * 1.8f)
            if (coverage(stronger, bounds, width) < coverage(alpha, bounds, width)) alpha = stronger
        }
        if (options.polarity == GlyphPolarity.Automatic &&
            coverage(alpha, bounds, width) > HEALTHY_COVERAGE_MAX
        ) {
            innerPlateRemoved(pixels, width, height, bounds, tolerance, alpha)?.let { peeled ->
                return finish(peeled, width, height, options)
            }
            val inverted = inverted(alpha, pixels, bounds, width)
            val invertedCoverage = coverage(inverted, bounds, width)
            alpha = if (invertedCoverage in INVERTED_COVERAGE_MIN..INVERTED_COVERAGE_MAX) {
                inverted
            } else {
                edgeMap(pixels, width, height)
            }
        }
        val leftovers =
            options.polarity == GlyphPolarity.Automatic && coverage(alpha, bounds, width) < LIFTED_COVERAGE_MIN
        return finish(if (leftovers) FloatArray(pixels.size) else alpha, width, height, options)
    }

    fun isUsable(alpha: FloatArray, width: Int, height: Int): Boolean {
        val coverage = coverageOf(alpha)
        if (coverage !in USABLE_COVERAGE_MIN..USABLE_COVERAGE_MAX) return false
        return GlyphNormalizer.measure(alpha, width, height).boxCoverage <= USABLE_BOX_FILL_MAX
    }

    private fun finish(
        alpha: FloatArray,
        width: Int,
        height: Int,
        options: GlyphExtractionOptions,
    ): FloatArray {
        val outlined = if (options.outlinePercent > 0) {
            val radius = max(
                1,
                (
                    options.outlinePercent.coerceIn(0, IconConversion.MAX_OUTLINE_PERCENT).toFloat() /
                        IconConversion.MAX_OUTLINE_PERCENT * OUTLINE_RADIUS_MAX
                    ).toInt(),
            )
            GlyphNormalizer.dilate(alpha, width, height, radius)
        } else {
            alpha
        }
        return GlyphNormalizer.normalize(
            outlined,
            width,
            height,
            glyphScalePercent = options.glyphScalePercent,
            safeZone = options.safeZone,
        )
    }

    fun toWhitePixels(alpha: FloatArray): IntArray =
        IntArray(alpha.size) { index ->
            val a = (alpha[index].coerceIn(0f, 1f) * CHANNEL_MAX).toInt()
            (a shl ALPHA_SHIFT) or WHITE_RGB
        }

    fun coverageOf(alpha: FloatArray): Float =
        if (alpha.isEmpty()) 0f else alpha.count { it > COVERAGE_THRESHOLD }.toFloat() / alpha.size

    private fun hasTransparentBorder(pixels: IntArray, width: Int, height: Int): Boolean {
        val bandX = max(1, (width * BORDER_BAND_FRACTION).toInt())
        val bandY = max(1, (height * BORDER_BAND_FRACTION).toInt())
        var border = 0
        var transparent = 0
        for (y in 0 until height) {
            for (x in 0 until width) {
                if (x >= bandX && x < width - bandX && y >= bandY && y < height - bandY) continue
                border++
                if (alphaOf(pixels[y * width + x]) < BORDER_TRANSPARENT_ALPHA) transparent++
            }
        }
        return border > 0 && transparent.toFloat() / border >= TRANSPARENT_BORDER_RATIO
    }

    private fun isPlate(pixels: IntArray, width: Int, bounds: Bounds): Boolean {
        val spanX = bounds.right - bounds.left + 1
        val spanY = bounds.bottom - bounds.top + 1
        if (spanX * PLATE_SPAN_MIN < width || spanY * PLATE_SPAN_MIN < pixels.size / width) return false
        var opaque = 0
        for (y in bounds.top..bounds.bottom) {
            for (x in bounds.left..bounds.right) {
                if (alphaOf(pixels[y * width + x]) >= OPAQUE_ALPHA) opaque++
            }
        }
        if (opaque < spanX * spanY * PLATE_FILL_MIN) return false
        val alpha = FloatArray(pixels.size) { alphaOf(pixels[it]) }
        val rim = ringIndexes(alpha, width, insetBounds(bounds)).map { toLab(pixels[it]) }
        if (rim.size < PLANAR_MIN_SAMPLES) return false
        val centre = mean(rim)
        return rim.map { distance(it, centre) }.average() <= PLATE_RIM_VARIANCE_MAX
    }

    private fun insetBounds(bounds: Bounds): Bounds {
        val inset = maxOf(1, (bounds.right - bounds.left) / PLATE_RIM_INSET_DIVISOR)
        return Bounds(bounds.left + inset, bounds.top + inset, bounds.right - inset, bounds.bottom - inset)
    }

    private fun innerPlateRemoved(
        pixels: IntArray,
        width: Int,
        height: Int,
        outer: Bounds,
        tolerance: Float,
        remaining: FloatArray,
    ): FloatArray? {
        val inner = coveredBounds(remaining, width, height) ?: return null
        val inset = maxOf(
            maxOf(inner.left - outer.left, outer.right - inner.right),
            maxOf(inner.top - outer.top, outer.bottom - inner.bottom),
        )
        if (inset < PEEL_MIN_INSET) return null
        val peeled = removeBackground(pixels, width, height, inner, tolerance, remaining, dominantOnly = true)
        return peeled.takeIf { coverage(it, inner, width) in PEEL_COVERAGE_MIN..HEALTHY_COVERAGE_MAX }
    }

    private fun clearTranslucentRim(alpha: FloatArray, width: Int, height: Int, bounds: Bounds) {
        val visited = BooleanArray(alpha.size)
        val queue = ArrayDeque<Int>()
        fun enter(x: Int, y: Int) {
            val index = y * width + x
            if (!visited[index] && alpha[index] < OPAQUE_ALPHA) {
                visited[index] = true
                queue.add(index)
            }
        }
        for (x in bounds.left..bounds.right) {
            enter(x, bounds.top)
            enter(x, bounds.bottom)
        }
        for (y in bounds.top..bounds.bottom) {
            enter(bounds.left, y)
            enter(bounds.right, y)
        }
        while (queue.isNotEmpty()) {
            val index = queue.removeFirst()
            alpha[index] = 0f
            for ((nx, ny) in neighbours(index % width, index / width, width, height)) {
                if (nx in bounds.left..bounds.right && ny in bounds.top..bounds.bottom) enter(nx, ny)
            }
        }
    }

    private fun coveredBounds(alpha: FloatArray, width: Int, height: Int): Bounds? {
        var left = width
        var top = height
        var right = -1
        var bottom = -1
        for (y in 0 until height) {
            for (x in 0 until width) {
                if (alpha[y * width + x] > COVERAGE_THRESHOLD) {
                    left = min(left, x)
                    top = min(top, y)
                    right = max(right, x)
                    bottom = max(bottom, y)
                }
            }
        }
        return if (right < left) null else Bounds(left, top, right, bottom)
    }

    private fun removeBackground(
        pixels: IntArray,
        width: Int,
        height: Int,
        bounds: Bounds,
        tolerance: Float,
        base: FloatArray = FloatArray(pixels.size) { alphaOf(pixels[it]) },
        dominantOnly: Boolean = false,
    ): FloatArray {
        val lab = labOf(pixels)
        val alpha = FloatArray(pixels.size) { index ->
            val x = index % width
            val y = index / width
            if (x in bounds.left..bounds.right && y in bounds.top..bounds.bottom) base[index] else 0f
        }
        clearTranslucentRim(alpha, width, height, bounds)
        val clusters = ringClusters(lab, alpha, width, bounds).let { if (dominantOnly) it.take(1) else it }
        val planar = if (dominantOnly) null else planarPlate(lab, alpha, width, bounds)
        fun toPlate(index: Int): Float {
            val clustered = clusters.minOf { distance(lab[index], it) }
            val fitted = planar?.distanceAt(lab[index], index % width, index / width) ?: clustered
            return min(clustered, fitted)
        }
        val flooded = BooleanArray(pixels.size)
        val queue = ArrayDeque<Int>()
        fun seed(index: Int) {
            if (!flooded[index] && alpha[index] > ALPHA_EPSILON &&
                toPlate(index) < tolerance * PLATE_TOLERANCE_FACTOR
            ) {
                flooded[index] = true
                queue.add(index)
            }
        }
        for (x in bounds.left..bounds.right) {
            seed(bounds.top * width + x)
            seed(bounds.bottom * width + x)
        }
        for (y in bounds.top..bounds.bottom) {
            seed(y * width + bounds.left)
            seed(y * width + bounds.right)
        }
        while (queue.isNotEmpty()) {
            val index = queue.removeFirst()
            val x = index % width
            val y = index / width
            for ((nx, ny) in neighbours(x, y, width, height)) {
                val next = ny * width + nx
                if (flooded[next] || alpha[next] <= ALPHA_EPSILON) continue
                val toPlate = toPlate(next)
                val localStep = distance(lab[next], lab[index])
                val stepLimit = maxOf(LOCAL_STEP, tolerance * PLATE_FADE_HIGH)
                if (toPlate < tolerance ||
                    (localStep < stepLimit && toPlate < tolerance * PLATE_TOLERANCE_FACTOR)
                ) {
                    flooded[next] = true
                    queue.add(next)
                }
            }
        }
        for (index in pixels.indices) {
            val toPlate = toPlate(index)
            val enclosedPlate = !flooded[index] && toPlate < tolerance
            if (!flooded[index] && !enclosedPlate) continue
            flooded[index] = true
            alpha[index] *= smoothstep(tolerance * PLATE_FADE_LOW, tolerance * PLATE_FADE_HIGH, toPlate)
        }
        return withoutHaze(alpha, flooded, width, height)
    }

    private fun withoutHaze(alpha: FloatArray, flooded: BooleanArray, width: Int, height: Int): FloatArray =
        FloatArray(alpha.size) { index ->
            val haze = flooded[index] && alpha[index] < HAZE_MAX &&
                neighbours(index % width, index / width, width, height).none { (x, y) ->
                    alpha[y * width + x] >= HAZE_MAX
                }
            if (haze) 0f else alpha[index]
        }

    private fun inverted(alpha: FloatArray, pixels: IntArray, bounds: Bounds, width: Int): FloatArray {
        val result = FloatArray(alpha.size)
        for (y in bounds.top..bounds.bottom) {
            for (x in bounds.left..bounds.right) {
                val index = y * width + x
                result[index] = alphaOf(pixels[index]) * (1f - alpha[index])
            }
        }
        return result
    }

    private fun edgeMap(pixels: IntArray, width: Int, height: Int): FloatArray {
        val lab = labOf(pixels)
        val blurred = blurredLuma(lab, width, height)
        val raw = FloatArray(pixels.size)
        for (y in 0 until height) {
            for (x in 0 until width) {
                val index = y * width + x
                if (alphaOf(pixels[index]) <= ALPHA_EPSILON) continue
                val gx = lumaAt(lab, width, height, x + 1, y) - lumaAt(lab, width, height, x - 1, y)
                val gy = lumaAt(lab, width, height, x, y + 1) - lumaAt(lab, width, height, x, y - 1)
                val gradient = sqrt(gx * gx + gy * gy)
                val signal = abs(lab[index].l - blurred[index]) * 1.6f + gradient
                raw[index] = alphaOf(pixels[index]) * smoothstep(EDGE_SIGNAL_LOW, EDGE_SIGNAL_HIGH, signal)
            }
        }
        val result = FloatArray(pixels.size)
        for (y in 0 until height) {
            for (x in 0 until width) {
                var best = 0f
                for (dy in -1..1) {
                    for (dx in -1..1) {
                        val nx = x + dx
                        val ny = y + dy
                        if (nx in 0 until width && ny in 0 until height) {
                            best = max(best, raw[ny * width + nx] * if (dx == 0 && dy == 0) 1f else NEIGHBOUR_FALLOFF)
                        }
                    }
                }
                result[y * width + x] = best
            }
        }
        return result
    }

    private fun coverage(alpha: FloatArray, bounds: Bounds, width: Int): Float {
        var inside = 0
        var covered = 0
        for (y in bounds.top..bounds.bottom) {
            for (x in bounds.left..bounds.right) {
                inside++
                if (alpha[y * width + x] > COVERAGE_THRESHOLD) covered++
            }
        }
        return if (inside == 0) 0f else covered.toFloat() / inside
    }

    private data class Bounds(val left: Int, val top: Int, val right: Int, val bottom: Int)

    private fun opaqueBounds(pixels: IntArray, width: Int, height: Int): Bounds? {
        var left = width
        var top = height
        var right = -1
        var bottom = -1
        for (y in 0 until height) {
            for (x in 0 until width) {
                if (alphaOf(pixels[y * width + x]) >= OPAQUE_ALPHA) {
                    left = min(left, x)
                    top = min(top, y)
                    right = max(right, x)
                    bottom = max(bottom, y)
                }
            }
        }
        return if (right < left) null else Bounds(left, top, right, bottom)
    }

    private fun ringIndexes(alpha: FloatArray, width: Int, bounds: Bounds): List<Int> {
        val ring = mutableListOf<Int>()
        for (y in bounds.top..bounds.bottom) {
            for (x in bounds.left..bounds.right) {
                val depth = min(
                    min(x - bounds.left, bounds.right - x),
                    min(y - bounds.top, bounds.bottom - y),
                )
                val index = y * width + x
                if (depth < RING_DEPTH && alpha[index] >= OPAQUE_ALPHA) ring += index
            }
        }
        return ring
    }

    private class PlanarPlate(private val coefficients: Array<FloatArray>, private val bounds: Bounds) {
        fun predictedAt(x: Int, y: Int): Lab {
            val u = (x - bounds.left).toFloat() / maxOf(1, bounds.right - bounds.left)
            val v = (y - bounds.top).toFloat() / maxOf(1, bounds.bottom - bounds.top)
            val channel = { c: FloatArray -> c[0] + c[1] * u + c[2] * v }
            return Lab(channel(coefficients[0]), channel(coefficients[1]), channel(coefficients[2]))
        }

        fun distanceAt(colour: Lab, x: Int, y: Int): Float = distance(colour, predictedAt(x, y))
    }

    private fun planarPlate(lab: Array<Lab>, alpha: FloatArray, width: Int, bounds: Bounds): PlanarPlate? {
        val ring = ringIndexes(alpha, width, bounds)
        if (ring.size < PLANAR_MIN_SAMPLES) return null
        val spanX = maxOf(1, bounds.right - bounds.left).toFloat()
        val spanY = maxOf(1, bounds.bottom - bounds.top).toFloat()
        val u = ring.map { (it % width - bounds.left) / spanX }
        val v = ring.map { (it / width - bounds.top) / spanY }
        val coefficients = listOf<(Lab) -> Float>({ it.l }, { it.a }, { it.b }).map { channelOf ->
            fitPlane(u, v, ring.map { channelOf(lab[it]) }) ?: return null
        }.toTypedArray()
        val plate = PlanarPlate(coefficients, bounds)
        val residual = sqrt(
            ring.sumOf { index ->
                val d = plate.distanceAt(lab[index], index % width, index / width)
                (d * d).toDouble()
            } / ring.size,
        ).toFloat()
        return plate.takeIf { residual <= PLANAR_FIT_MAX_RESIDUAL }
    }

    private fun fitPlane(u: List<Float>, v: List<Float>, f: List<Float>): FloatArray? {
        var n = 0.0
        var su = 0.0
        var sv = 0.0
        var suu = 0.0
        var suv = 0.0
        var svv = 0.0
        var sf = 0.0
        var suf = 0.0
        var svf = 0.0
        for (i in f.indices) {
            n += 1
            su += u[i]
            sv += v[i]
            suu += u[i] * u[i]
            suv += u[i] * v[i]
            svv += v[i] * v[i]
            sf += f[i]
            suf += u[i] * f[i]
            svf += v[i] * f[i]
        }
        val det = n * (suu * svv - suv * suv) - su * (su * svv - suv * sv) + sv * (su * suv - suu * sv)
        if (abs(det) < DETERMINANT_EPSILON) return null
        val c0 = (sf * (suu * svv - suv * suv) - su * (suf * svv - suv * svf) + sv * (suf * suv - suu * svf)) / det
        val c1 = (n * (suf * svv - suv * svf) - sf * (su * svv - suv * sv) + sv * (su * svf - suf * sv)) / det
        val c2 = (n * (suu * svf - suf * suv) - su * (su * svf - suf * sv) + sf * (su * suv - suu * sv)) / det
        return floatArrayOf(c0.toFloat(), c1.toFloat(), c2.toFloat())
    }

    private fun ringClusters(lab: Array<Lab>, alpha: FloatArray, width: Int, bounds: Bounds): List<Lab> {
        val ring = ringIndexes(alpha, width, bounds).map { lab[it] }
        if (ring.isEmpty()) return listOf(Lab(1f, 0f, 0f))
        var first = ring.first()
        var second = ring.maxByOrNull { distance(it, first) } ?: first
        repeat(CLUSTER_ITERATIONS) {
            val firstGroup = ring.filter { distance(it, first) <= distance(it, second) }
            val secondGroup = ring.filter { distance(it, first) > distance(it, second) }
            if (firstGroup.isNotEmpty()) first = mean(firstGroup)
            if (secondGroup.isNotEmpty()) second = mean(secondGroup)
        }
        if (distance(first, second) < CLUSTER_MERGE_DISTANCE) return listOf(mean(ring))
        val firstShare = ring.count { distance(it, first) <= distance(it, second) }
        return if (firstShare * 2 >= ring.size) listOf(first, second) else listOf(second, first)
    }

    private fun colourVariance(pixels: IntArray): Float {
        val opaque = pixels.filter { alphaOf(it) >= OPAQUE_ALPHA }
        if (opaque.size < VARIANCE_MIN_PIXELS) return 0f
        val lab = opaque.map { toLab(it) }
        val centre = mean(lab)
        return lab.map { distance(it, centre) }.average().toFloat()
    }

    private fun dominantColour(pixels: IntArray): Lab {
        val opaque = pixels.filter { alphaOf(it) >= OPAQUE_ALPHA }
        if (opaque.isEmpty()) return Lab(1f, 0f, 0f)
        val buckets = opaque.groupBy { pixel ->
            val r = ((pixel shr 16) and 0xFF) / 32
            val g = ((pixel shr 8) and 0xFF) / 32
            val b = (pixel and 0xFF) / 32
            (r shl 6) or (g shl 3) or b
        }
        val largest = buckets.values.maxByOrNull { it.size } ?: opaque
        return mean(largest.map { toLab(it) })
    }

    private fun blurredLuma(lab: Array<Lab>, width: Int, height: Int): FloatArray {
        var current = FloatArray(lab.size) { lab[it].l }
        repeat(2) {
            val next = FloatArray(current.size)
            for (y in 0 until height) {
                for (x in 0 until width) {
                    var sum = 0f
                    var count = 0
                    for (dy in -1..1) {
                        for (dx in -1..1) {
                            val nx = x + dx
                            val ny = y + dy
                            if (nx in 0 until width && ny in 0 until height) {
                                sum += current[ny * width + nx]
                                count++
                            }
                        }
                    }
                    next[y * width + x] = sum / count
                }
            }
            current = next
        }
        return current
    }

    private fun neighbours(x: Int, y: Int, width: Int, height: Int): List<Pair<Int, Int>> =
        listOf(x - 1 to y, x + 1 to y, x to y - 1, x to y + 1)
            .filter { (nx, ny) -> nx in 0 until width && ny in 0 until height }

    private fun lumaAt(lab: Array<Lab>, width: Int, height: Int, x: Int, y: Int): Float =
        lab[y.coerceIn(0, height - 1) * width + x.coerceIn(0, width - 1)].l

    private fun alphaOf(pixel: Int): Float = ((pixel ushr ALPHA_SHIFT) and ALPHA_CHANNEL_MASK) / CHANNEL_MAX

    private fun smoothstep(low: Float, high: Float, value: Float): Float {
        val t = ((value - low) / (high - low)).coerceIn(0f, 1f)
        return t * t * (SMOOTHSTEP_FACTOR - 2f * t)
    }

    private data class Lab(val l: Float, val a: Float, val b: Float)

    private fun labOf(pixels: IntArray): Array<Lab> = Array(pixels.size) { toLab(pixels[it]) }

    private fun mean(colours: List<Lab>): Lab = Lab(
        colours.map { it.l }.average().toFloat(),
        colours.map { it.a }.average().toFloat(),
        colours.map { it.b }.average().toFloat(),
    )

    private fun distance(first: Lab, second: Lab): Float {
        val dl = first.l - second.l
        val da = first.a - second.a
        val db = first.b - second.b
        return sqrt(dl * dl + da * da + db * db)
    }

    private fun toLab(pixel: Int): Lab {
        fun linear(channel: Int): Float {
            val value = channel / CHANNEL_MAX
            return if (value <= SRGB_LINEAR_THRESHOLD) {
                value / SRGB_LINEAR_DIVISOR
            } else {
                ((value + SRGB_GAMMA_OFFSET) / SRGB_GAMMA_DIVISOR).pow(SRGB_GAMMA_EXPONENT)
            }
        }
        val r = linear((pixel shr 16) and 0xFF)
        val g = linear((pixel shr 8) and 0xFF)
        val b = linear(pixel and 0xFF)
        val l = cbrt(0.4122214708f * r + 0.5363325363f * g + 0.0514459929f * b)
        val m = cbrt(0.2119034982f * r + 0.6806995451f * g + 0.1073969566f * b)
        val s = cbrt(0.0883024619f * r + 0.2817188376f * g + 0.6299787005f * b)
        return Lab(
            l = 0.2104542553f * l + 0.7936177850f * m - 0.0040720468f * s,
            a = 1.9779984951f * l - 2.4285922050f * m + 0.4505937099f * s,
            b = 0.0259040371f * l + 0.7827717662f * m - 0.8086757660f * s,
        )
    }

    private fun cbrt(value: Float): Float = value.toDouble().let { kotlin.math.cbrt(it) }.toFloat()
}
