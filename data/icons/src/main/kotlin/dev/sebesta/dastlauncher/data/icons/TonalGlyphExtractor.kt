package dev.sebesta.dastlauncher.data.icons

import kotlin.math.abs
import kotlin.math.pow

private const val CHANNEL_MAX = 255f
private const val ALPHA_SHIFT = 24
private const val OPAQUE = 0.5f
private const val RING_FRACTION = 0.08f
private const val RED_WEIGHT = 0.2126f
private const val GREEN_WEIGHT = 0.7152f
private const val BLUE_WEIGHT = 0.0722f
private const val SPREAD_PERCENTILE = 0.95f
private const val FLAT_SPREAD = 0.08f
private const val TONE_GAMMA = 0.8f
private const val COVERED = 0.5f
private const val MIN_COVERAGE = 0.02f
private const val MAX_COVERAGE = 0.9f
private const val MEDIAN = 0.5f
private const val CHANNEL_MASK = 0xFF
private const val RED_SHIFT = 16
private const val GREEN_SHIFT = 8

internal object TonalGlyphExtractor {
    fun alpha(pixels: IntArray, width: Int, height: Int): FloatArray? {
        if (pixels.isEmpty()) return null
        val opacity = FloatArray(pixels.size) { alphaOf(pixels[it]) }
        val luma = FloatArray(pixels.size) { lumaOf(pixels[it]) }
        val background = backgroundLuma(opacity, luma, width, height) ?: return null
        val distance = FloatArray(pixels.size) { abs(luma[it] - background) * opacity[it] }
        val spread = percentile(distance.filterIndexed { index, _ -> opacity[index] >= OPAQUE }, SPREAD_PERCENTILE)
        if (spread < FLAT_SPREAD) return null
        val tonal = FloatArray(pixels.size) { index ->
            (distance[index] / spread).coerceIn(0f, 1f).pow(TONE_GAMMA) * opacity[index]
        }
        val coverage = tonal.count { it > COVERED }.toFloat() / tonal.size
        return tonal.takeIf { coverage in MIN_COVERAGE..MAX_COVERAGE }
    }

    private fun backgroundLuma(opacity: FloatArray, luma: FloatArray, width: Int, height: Int): Float? {
        val band = maxOf(1, (minOf(width, height) * RING_FRACTION).toInt())
        val ring = mutableListOf<Float>()
        for (y in 0 until height) {
            for (x in 0 until width) {
                val inRing = x < band || y < band || x >= width - band || y >= height - band
                val index = y * width + x
                if (inRing && opacity[index] >= OPAQUE) ring += luma[index]
            }
        }
        if (ring.isNotEmpty()) return percentile(ring, MEDIAN)
        val opaque = luma.filterIndexed { index, _ -> opacity[index] >= OPAQUE }
        return if (opaque.isEmpty()) null else percentile(opaque, MEDIAN)
    }

    private fun percentile(values: List<Float>, fraction: Float): Float {
        if (values.isEmpty()) return 0f
        val sorted = values.sorted()
        return sorted[((sorted.size - 1) * fraction).toInt()]
    }

    private fun alphaOf(pixel: Int): Float = ((pixel ushr ALPHA_SHIFT) and CHANNEL_MASK) / CHANNEL_MAX

    private fun lumaOf(pixel: Int): Float =
        (
            RED_WEIGHT * ((pixel shr RED_SHIFT) and CHANNEL_MASK) +
                GREEN_WEIGHT * ((pixel shr GREEN_SHIFT) and CHANNEL_MASK) +
                BLUE_WEIGHT * (pixel and CHANNEL_MASK)
            ) / CHANNEL_MAX
}
