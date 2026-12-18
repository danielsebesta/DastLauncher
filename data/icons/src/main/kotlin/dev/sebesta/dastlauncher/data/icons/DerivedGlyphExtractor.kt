package dev.sebesta.dastlauncher.data.icons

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
private const val TARGET_FRACTION = 0.60f
private const val MAX_UPSCALE = 2f
private const val ALPHA_EPSILON = 0.04f

/**
 * Extracts a themed glyph alpha mask from a small ARGB pixel buffer, purely in Kotlin.
 *
 * The caller renders at most a 96x96 working bitmap off the main thread and tints the white
 * result. Colour work happens in OKLab so a saturated detail on a pale plate counts as much
 * as a dark one; every threshold below is a perceptual distance, not a channel difference.
 */
internal object DerivedGlyphExtractor {

    /**
     * Glyph from an adaptive icon's foreground alone, or null when the foreground is opaque
     * to its border and the caller must fall back to the composed icon. A one-colour glyph
     * keeps its own alpha untouched; a multicolour object keeps its outline with the inner
     * detail drawn as graded alpha instead of one flat silhouette.
     */
    fun fromForeground(pixels: IntArray, width: Int, height: Int): FloatArray? {
        if (!hasTransparentBorder(pixels, width, height)) return null
        val alpha = FloatArray(pixels.size) { alphaOf(pixels[it]) }
        val variance = colourVariance(pixels)
        if (variance <= CLEAN_VARIANCE) return alpha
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
        return alpha
    }

    /**
     * Glyph from a legacy or flattened opaque icon: the plate colour is sampled from a ring
     * just inside the opaque bounds and removed with a soft flood fill from the edge, so
     * enclosed details of the same colour survive. When the result would still be a solid
     * block, polarity inversion and finally a local-contrast edge map take over.
     */
    fun fromLegacy(pixels: IntArray, width: Int, height: Int, contrast: Float = 0f): FloatArray {
        val bounds = opaqueBounds(pixels, width, height) ?: return FloatArray(pixels.size)
        val tolerance = BASE_TOLERANCE * (1f - 0.35f * contrast.coerceIn(0f, 1f))
        var alpha = removeBackground(pixels, width, height, bounds, tolerance)
        if (coverage(alpha, bounds, width) > HEALTHY_COVERAGE_MAX) {
            val stronger = removeBackground(pixels, width, height, bounds, tolerance * 1.8f)
            if (coverage(stronger, bounds, width) < coverage(alpha, bounds, width)) alpha = stronger
        }
        if (coverage(alpha, bounds, width) > HEALTHY_COVERAGE_MAX) {
            val inverted = inverted(alpha, pixels, bounds, width)
            val invertedCoverage = coverage(inverted, bounds, width)
            alpha = if (invertedCoverage in INVERTED_COVERAGE_MIN..INVERTED_COVERAGE_MAX) {
                inverted
            } else {
                edgeMap(pixels, width, height)
            }
        }
        return normalise(alpha, width, height)
    }

    /** White ARGB pixels for [alpha], ready for the screen to tint. */
    fun toWhitePixels(alpha: FloatArray): IntArray =
        IntArray(alpha.size) { index ->
            val a = (alpha[index].coerceIn(0f, 1f) * CHANNEL_MAX).toInt()
            (a shl 24) or 0x00FFFFFF
        }

    fun coverageOf(alpha: FloatArray): Float =
        if (alpha.isEmpty()) 0f else alpha.count { it > 0.5f }.toFloat() / alpha.size

    private fun hasTransparentBorder(pixels: IntArray, width: Int, height: Int): Boolean {
        val bandX = max(1, (width * BORDER_BAND_FRACTION).toInt())
        val bandY = max(1, (height * BORDER_BAND_FRACTION).toInt())
        var border = 0
        var transparent = 0
        for (y in 0 until height) {
            for (x in 0 until width) {
                if (x >= bandX && x < width - bandX && y >= bandY && y < height - bandY) continue
                border++
                if (alphaOf(pixels[y * width + x]) < 0.1f) transparent++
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
                clusters.minOf { distance(lab[index], it) } < tolerance * 2.2f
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
                if (toPlate < tolerance || (localStep < LOCAL_STEP && toPlate < tolerance * 2.2f)) {
                    flooded[next] = true
                    queue.add(next)
                }
            }
        }
        for (index in pixels.indices) {
            if (!flooded[index]) continue
            val toPlate = clusters.minOf { distance(lab[index], it) }
            alpha[index] *= smoothstep(tolerance * 0.55f, tolerance * 1.7f, toPlate)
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
                raw[index] = alphaOf(pixels[index]) * smoothstep(0.025f, 0.14f, signal)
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
                            best = max(best, raw[ny * width + nx] * if (dx == 0 && dy == 0) 1f else 0.75f)
                        }
                    }
                }
                result[y * width + x] = best
            }
        }
        return result
    }

    private fun normalise(alpha: FloatArray, width: Int, height: Int): FloatArray {
        var left = width
        var top = height
        var right = -1
        var bottom = -1
        for (y in 0 until height) {
            for (x in 0 until width) {
                if (alpha[y * width + x] > 0.1f) {
                    left = min(left, x)
                    top = min(top, y)
                    right = max(right, x)
                    bottom = max(bottom, y)
                }
            }
        }
        if (right < left || bottom < top) return alpha
        val glyphWidth = right - left + 1
        val glyphHeight = bottom - top + 1
        val target = min(width, height) * TARGET_FRACTION
        val scale = min(target / max(glyphWidth, glyphHeight), MAX_UPSCALE)
        val scaledWidth = max(1, (glyphWidth * scale).toInt())
        val scaledHeight = max(1, (glyphHeight * scale).toInt())
        val offsetX = (width - scaledWidth) / 2
        val offsetY = (height - scaledHeight) / 2
        val result = FloatArray(alpha.size)
        for (y in 0 until scaledHeight) {
            for (x in 0 until scaledWidth) {
                val sourceX = left + (x + 0.5f) / scale - 0.5f
                val sourceY = top + (y + 0.5f) / scale - 0.5f
                result[(offsetY + y) * width + offsetX + x] = sample(alpha, width, height, sourceX, sourceY)
            }
        }
        return result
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

    private fun coverage(alpha: FloatArray, bounds: Bounds, width: Int): Float {
        var inside = 0
        var covered = 0
        for (y in bounds.top..bounds.bottom) {
            for (x in bounds.left..bounds.right) {
                inside++
                if (alpha[y * width + x] > 0.5f) covered++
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
        repeat(6) {
            val firstGroup = ring.filter { distance(it, first) <= distance(it, second) }
            val secondGroup = ring.filter { distance(it, first) > distance(it, second) }
            if (firstGroup.isNotEmpty()) first = mean(firstGroup)
            if (secondGroup.isNotEmpty()) second = mean(secondGroup)
        }
        return if (distance(first, second) < 0.05f) listOf(mean(ring)) else listOf(first, second)
    }

    private fun colourVariance(pixels: IntArray): Float {
        val opaque = pixels.filter { alphaOf(it) >= OPAQUE_ALPHA }
        if (opaque.size < 16) return 0f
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

    private fun alphaOf(pixel: Int): Float = ((pixel ushr 24) and 0xFF) / CHANNEL_MAX

    private fun smoothstep(low: Float, high: Float, value: Float): Float {
        val t = ((value - low) / (high - low)).coerceIn(0f, 1f)
        return t * t * (3f - 2f * t)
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
            return if (value <= 0.04045f) value / 12.92f else ((value + 0.055f) / 1.055f).pow(2.4f)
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
