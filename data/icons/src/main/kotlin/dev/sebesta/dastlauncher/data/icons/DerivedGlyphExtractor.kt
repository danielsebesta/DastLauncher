package dev.sebesta.dastlauncher.data.icons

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
private const val USABLE_COVERAGE_MIN = 0.01f
private const val USABLE_COVERAGE_MAX = 0.92f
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

/**
 * The per-icon knobs of one extraction, from [IconConversion]. Defaults reproduce the extraction as it
 * behaved before per-icon settings: automatic polarity, the extractor's own tolerance, automatic
 * optical size capped only by the tile.
 */
internal data class GlyphExtractionOptions(
    val contrast: Float = 0f,
    val backgroundTolerancePercent: Int = IconConversion.DEFAULT_TOLERANCE_PERCENT,
    val polarity: GlyphPolarity = GlyphPolarity.Automatic,
    val outlinePercent: Int = 0,
    val glyphScalePercent: Int = IconConversion.DEFAULT_GLYPH_SCALE_PERCENT,
    val safeZoneFraction: Float = 1f,
) {
    companion object {
        /** The options one icon's conversion asks for; [contrastPercent] is the resolved contrast. */
        fun from(conversion: IconConversion, contrastPercent: Int, safeZoneFraction: Float) =
            GlyphExtractionOptions(
                contrast = contrastPercent.coerceIn(0, IconConversion.MAX_CONTRAST_PERCENT).toFloat() /
                    IconConversion.MAX_CONTRAST_PERCENT,
                backgroundTolerancePercent = conversion.backgroundTolerancePercent,
                polarity = conversion.polarity,
                outlinePercent = conversion.outlinePercent,
                glyphScalePercent = conversion.glyphScalePercent,
                safeZoneFraction = safeZoneFraction,
            )
    }
}

/**
 * Extracts a themed glyph alpha mask from a small ARGB pixel buffer, purely in Kotlin.
 *
 * The caller renders at most a 96x96 working bitmap off the main thread and tints the white
 * result. Colour work happens in OKLab so a saturated detail on a pale plate counts as much
 * as a dark one; every threshold below is a perceptual distance, not a channel difference.
 */
@Suppress("TooManyFunctions", "CyclomaticComplexMethod", "ComplexCondition", "NestedBlockDepth")
internal object DerivedGlyphExtractor {

    /**
     * Glyph from an adaptive icon's foreground alone, or null when the foreground is opaque
     * to its border and the caller must fall back to the composed icon. A one-colour glyph
     * keeps its own alpha untouched; a multicolour object keeps its outline with the inner
     * detail drawn as graded alpha instead of one flat silhouette.
     */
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

    /**
     * Glyph from a legacy or flattened opaque icon: the plate colour is sampled from a ring
     * just inside the opaque bounds and removed with a soft flood fill from the edge, so
     * enclosed details of the same colour survive. When the result would still be a solid
     * block, polarity inversion and finally a local-contrast edge map take over.
     */
    fun fromLegacy(pixels: IntArray, width: Int, height: Int, contrast: Float = 0f): FloatArray =
        fromLegacy(pixels, width, height, GlyphExtractionOptions(contrast = contrast))

    fun fromLegacy(
        pixels: IntArray,
        width: Int,
        height: Int,
        options: GlyphExtractionOptions,
    ): FloatArray {
        // A transparent border means the alpha channel already separates the drawing from the
        // background, so the glyph is the icon's own alpha. Plate removal must not run here: a dark
        // mark on transparency is the same colour as the transparent pixels' black, and the flood
        // would erase the mark it exists to keep. Hand-set inversion still goes through plate removal.
        if (options.polarity == GlyphPolarity.Automatic && hasTransparentBorder(pixels, width, height)) {
            val ownAlpha = FloatArray(pixels.size) { alphaOf(pixels[it]) }
            return finish(ownAlpha, width, height, options)
        }
        val bounds = opaqueBounds(pixels, width, height) ?: return FloatArray(pixels.size)
        // The tolerance setting scales the extractor's own tolerance: the default 50% is exactly the
        // old behaviour, 0 keeps half again as much plate colour, 100 removes half again as much.
        // Contrast raises the tolerance the same way: a mark only just unlike the plate is faint
        // detail, and tightening the extraction drops it instead of keeping it stronger.
        val toleranceScale = 0.5f + options.backgroundTolerancePercent.coerceIn(0, 100) / 100f
        val tolerance = BASE_TOLERANCE * toleranceScale *
            (1f + CONTRAST_TOLERANCE_GAIN * options.contrast.coerceIn(0f, 1f))
        var alpha = removeBackground(pixels, width, height, bounds, tolerance)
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
            val inverted = inverted(alpha, pixels, bounds, width)
            val invertedCoverage = coverage(inverted, bounds, width)
            alpha = if (invertedCoverage in INVERTED_COVERAGE_MIN..INVERTED_COVERAGE_MAX) {
                inverted
            } else {
                edgeMap(pixels, width, height)
            }
        }
        return finish(alpha, width, height, options)
    }

    /**
     * Whether an extracted mask reads as a glyph at all. Near-empty means extraction found no drawing;
     * near-solid means the plate survived whole. Either way the caller falls back (category glyph,
     * then the neutral ring) instead of showing a blank or a block. A polarity the person set by hand
     * is honoured before this check, so a deliberately inverted solid plate still counts as usable
     * only when it has a cut-out drawing in it.
     */
    fun isUsable(alpha: FloatArray): Boolean {
        val coverage = coverageOf(alpha)
        return coverage in USABLE_COVERAGE_MIN..USABLE_COVERAGE_MAX
    }

    /** Outline first, then optical normalisation, so the thicker glyph is measured at its final size. */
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
            safeZoneFraction = options.safeZoneFraction,
        )
    }

    /** White ARGB pixels for [alpha], ready for the screen to tint. */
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

    private fun removeBackground(
        pixels: IntArray,
        width: Int,
        height: Int,
        bounds: Bounds,
        tolerance: Float,
    ): FloatArray {
        val lab = labOf(pixels)
        val clusters = ringClusters(lab, pixels, width, bounds)
        val alpha = FloatArray(pixels.size) { alphaOf(pixels[it]) }
        val flooded = BooleanArray(pixels.size)
        val queue = ArrayDeque<Int>()
        fun seed(index: Int) {
            if (!flooded[index] && alpha[index] > ALPHA_EPSILON &&
                clusters.minOf { distance(lab[index], it) } < tolerance * PLATE_TOLERANCE_FACTOR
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
                val toPlate = clusters.minOf { distance(lab[next], it) }
                val localStep = distance(lab[next], lab[index])
                // The flood also crosses into colours inside the plate's fade band, so a mark only
                // just unlike the plate floods (and fades) once contrast has widened the band past
                // it, while a strong glyph colour still walls enclosed details off from the plate.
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
            if (!flooded[index]) continue
            val toPlate = clusters.minOf { distance(lab[index], it) }
            alpha[index] *= smoothstep(tolerance * PLATE_FADE_LOW, tolerance * PLATE_FADE_HIGH, toPlate)
        }
        return alpha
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
        // Thicken one pixel so raster lines and keys stay readable at glyph size.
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

    private fun ringClusters(lab: Array<Lab>, pixels: IntArray, width: Int, bounds: Bounds): List<Lab> {
        val ring = mutableListOf<Lab>()
        for (y in bounds.top..bounds.bottom) {
            for (x in bounds.left..bounds.right) {
                val depth = min(
                    min(x - bounds.left, bounds.right - x),
                    min(y - bounds.top, bounds.bottom - y),
                )
                val index = y * width + x
                if (depth < RING_DEPTH && alphaOf(pixels[index]) >= OPAQUE_ALPHA) ring += lab[index]
            }
        }
        if (ring.isEmpty()) return listOf(Lab(1f, 0f, 0f))
        var first = ring.first()
        var second = ring.maxByOrNull { distance(it, first) } ?: first
        repeat(CLUSTER_ITERATIONS) {
            val firstGroup = ring.filter { distance(it, first) <= distance(it, second) }
            val secondGroup = ring.filter { distance(it, first) > distance(it, second) }
            if (firstGroup.isNotEmpty()) first = mean(firstGroup)
            if (secondGroup.isNotEmpty()) second = mean(secondGroup)
        }
        return if (distance(first, second) < CLUSTER_MERGE_DISTANCE) listOf(mean(ring)) else listOf(first, second)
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
