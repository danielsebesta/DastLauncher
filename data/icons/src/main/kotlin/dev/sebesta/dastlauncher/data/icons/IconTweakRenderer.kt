package dev.sebesta.dastlauncher.data.icons

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import androidx.core.graphics.createBitmap
import dev.sebesta.dastlauncher.data.settings.IconTweaks

private const val CHANNEL_MAX = 255
private const val MID_GREY = 128f
private const val MAX_CONTRAST_GAIN = 0.8f
private const val WORKING_SIZE = 96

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
     * A white glyph extracted from a colour icon, which the screen tints. Extraction runs on a
     * 96x96 working bitmap in [DerivedGlyphExtractor]; [contrastPercent] tightens the soft edge.
     */
    fun glyphOf(source: Bitmap, contrastPercent: Int): Bitmap {
        val working = workingBitmap(source)
        val alpha = DerivedGlyphExtractor.fromLegacy(
            pixelsOf(working),
            working.width,
            working.height,
            contrast = contrastPercent.coerceIn(0, IconTweaks.MAX_CONTRAST_PERCENT).toFloat() /
                IconTweaks.MAX_CONTRAST_PERCENT,
        )
        return scaledGlyph(alpha, working.width, working.height, source.width, source.height)
    }

    /**
     * A white glyph from an adaptive foreground alone, or null when the foreground is opaque
     * to its border and the composed icon must go through [glyphOf] instead.
     */
    fun glyphFromForeground(source: Bitmap): Bitmap? {
        val working = workingBitmap(source)
        val alpha = DerivedGlyphExtractor.fromForeground(pixelsOf(working), working.width, working.height)
            ?: return null
        return scaledGlyph(alpha, working.width, working.height, source.width, source.height)
    }

    private fun workingBitmap(source: Bitmap): Bitmap =
        if (source.width <= WORKING_SIZE && source.height <= WORKING_SIZE) {
            source
        } else {
            Bitmap.createScaledBitmap(source, WORKING_SIZE, WORKING_SIZE, true)
        }

    private fun pixelsOf(bitmap: Bitmap): IntArray {
        val pixels = IntArray(bitmap.width * bitmap.height)
        bitmap.getPixels(pixels, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height)
        return pixels
    }

    private fun scaledGlyph(alpha: FloatArray, width: Int, height: Int, outWidth: Int, outHeight: Int): Bitmap {
        val glyph = createBitmap(width, height)
        val pixels = DerivedGlyphExtractor.toWhitePixels(alpha)
        glyph.setPixels(pixels, 0, width, 0, 0, width, height)
        return if (width == outWidth && height == outHeight) {
            glyph
        } else {
            Bitmap.createScaledBitmap(glyph, outWidth, outHeight, true)
        }
    }
}
