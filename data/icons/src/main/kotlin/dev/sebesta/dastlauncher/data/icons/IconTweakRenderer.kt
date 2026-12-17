package dev.sebesta.dastlauncher.data.icons

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import androidx.core.graphics.createBitmap
import dev.sebesta.dastlauncher.data.settings.IconTweaks
import kotlin.math.abs
import kotlin.math.max

private const val CHANNEL_MAX = 255
private const val MID_GREY = 128f
private const val MAX_CONTRAST_GAIN = 0.8f
private const val EDGE_LOW_START = 0.2f
private const val EDGE_LOW_SPAN = 0.2f
private const val EDGE_HIGH_START = 0.55f
private const val EDGE_HIGH_SPAN = 0.15f
private const val MIN_EDGE_WIDTH = 0.04f
private const val OPAQUE_CORNER_ALPHA = 200
private const val CORNER_COUNT = 4
private const val SMOOTHSTEP_LINEAR = 3f
private const val SMOOTHSTEP_CUBIC = 2f

/** Reworks a drawn icon: a tinted glyph cut out of a colour icon, a contrast boost and inverted colours. */
internal object IconTweakRenderer {
    /** Whether [tweaks] change how a colour icon looks once it is drawn. */
    fun changesColour(tweaks: IconTweaks): Boolean = tweaks.contrastPercent > 0 || tweaks.invert

    /** A copy of [source] with contrast pushed apart and, when asked, light and dark swapped. */
    fun recolour(source: Bitmap, tweaks: IconTweaks): Bitmap {
        val matrix = ColorMatrix()
        if (tweaks.invert) {
            matrix.postConcat(
                ColorMatrix(
                    floatArrayOf(
                        -1f, 0f, 0f, 0f, CHANNEL_MAX.toFloat(),
                        0f, -1f, 0f, 0f, CHANNEL_MAX.toFloat(),
                        0f, 0f, -1f, 0f, CHANNEL_MAX.toFloat(),
                        0f, 0f, 0f, 1f, 0f,
                    ),
                ),
            )
        }
        if (tweaks.contrastPercent > 0) {
            val gain = 1f + MAX_CONTRAST_GAIN * tweaks.contrastPercent / IconTweaks.MAX_CONTRAST_PERCENT
            val shift = MID_GREY * (1f - gain)
            matrix.postConcat(
                ColorMatrix(
                    floatArrayOf(
                        gain, 0f, 0f, 0f, shift,
                        0f, gain, 0f, 0f, shift,
                        0f, 0f, gain, 0f, shift,
                        0f, 0f, 0f, 1f, 0f,
                    ),
                ),
            )
        }
        val output = createBitmap(source.width, source.height)
        val paint = Paint(Paint.FILTER_BITMAP_FLAG).apply { colorFilter = ColorMatrixColorFilter(matrix) }
        Canvas(output).drawBitmap(source, 0f, 0f, paint)
        return output
    }

    /**
     * A white glyph whose alpha is how far each pixel stands out from the icon's background, which the screen tints.
     * A transparent background means the icon's own alpha is the glyph; an opaque one is estimated from the corners.
     * [contrastPercent] narrows the soft edge, so a higher value gives a bolder, harder cut.
     */
    fun glyphOf(source: Bitmap, contrastPercent: Int): Bitmap {
        val width = source.width
        val height = source.height
        val pixels = IntArray(width * height)
        source.getPixels(pixels, 0, width, 0, 0, width, height)
        val background = cornerBackground(pixels, width, height)
        val boost = contrastPercent.coerceIn(0, IconTweaks.MAX_CONTRAST_PERCENT).toFloat() /
            IconTweaks.MAX_CONTRAST_PERCENT
        val low = EDGE_LOW_START + EDGE_LOW_SPAN * boost
        val high = max(low + MIN_EDGE_WIDTH, EDGE_HIGH_START - EDGE_HIGH_SPAN * boost)
        for (index in pixels.indices) {
            val signal = signalOf(pixels[index], background)
            val alpha = (smoothstep(low, high, signal) * CHANNEL_MAX).toInt()
            pixels[index] = Color.argb(alpha, CHANNEL_MAX, CHANNEL_MAX, CHANNEL_MAX)
        }
        val output = createBitmap(width, height)
        output.setPixels(pixels, 0, width, 0, 0, width, height)
        return output
    }

    private fun cornerBackground(pixels: IntArray, width: Int, height: Int): Int? {
        val corners = intArrayOf(
            pixels[0],
            pixels[width - 1],
            pixels[(height - 1) * width],
            pixels[height * width - 1],
        )
        if (corners.count { Color.alpha(it) >= OPAQUE_CORNER_ALPHA } < CORNER_COUNT) return null
        return Color.rgb(
            corners.sumOf { Color.red(it) } / CORNER_COUNT,
            corners.sumOf { Color.green(it) } / CORNER_COUNT,
            corners.sumOf { Color.blue(it) } / CORNER_COUNT,
        )
    }

    private fun signalOf(pixel: Int, background: Int?): Float {
        val alpha = Color.alpha(pixel) / CHANNEL_MAX.toFloat()
        if (background == null) return alpha
        val distance = max(
            abs(Color.red(pixel) - Color.red(background)),
            max(abs(Color.green(pixel) - Color.green(background)), abs(Color.blue(pixel) - Color.blue(background))),
        )
        return alpha * distance / CHANNEL_MAX
    }

    private fun smoothstep(low: Float, high: Float, value: Float): Float {
        val t = ((value - low) / (high - low)).coerceIn(0f, 1f)
        return t * t * (SMOOTHSTEP_LINEAR - SMOOTHSTEP_CUBIC * t)
    }
}
