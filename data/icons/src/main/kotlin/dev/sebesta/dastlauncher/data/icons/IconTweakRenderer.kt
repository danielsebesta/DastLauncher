package dev.sebesta.dastlauncher.data.icons

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import androidx.core.graphics.createBitmap
import androidx.core.graphics.scale
import dev.sebesta.dastlauncher.core.designsystem.shape.GlyphSafeZone
import dev.sebesta.dastlauncher.data.icons.conversion.GlyphInversion
import dev.sebesta.dastlauncher.data.icons.conversion.GlyphNormalizer
import dev.sebesta.dastlauncher.data.icons.conversion.IconConversion
import dev.sebesta.dastlauncher.data.settings.IconTweaks

private const val CHANNEL_MAX = 255
private const val MID_GREY = 128f
private const val MAX_CONTRAST_GAIN = 0.8f
private const val WORKING_SIZE = 96

@Suppress("TooManyFunctions")
internal object IconTweakRenderer {
    fun changesColour(tweaks: IconTweaks): Boolean = tweaks.contrastPercent > 0 || tweaks.invert

    fun resolvedContrastPercent(tweaks: IconTweaks, conversion: IconConversion): Int =
        (conversion.contrastPercent ?: tweaks.contrastPercent)
            .coerceIn(0, IconConversion.MAX_CONTRAST_PERCENT)

    fun changesColour(tweaks: IconTweaks, conversion: IconConversion): Boolean =
        resolvedContrastPercent(tweaks, conversion) > 0 || tweaks.invert || conversion.invert

    fun recolour(source: Bitmap, tweaks: IconTweaks): Bitmap =
        recolour(source, tweaks, IconConversion.NEUTRAL)

    fun recolour(source: Bitmap, tweaks: IconTweaks, conversion: IconConversion): Bitmap {
        val contrastPercent = resolvedContrastPercent(tweaks, conversion)
        val matrix = ColorMatrix()
        if (tweaks.invert xor conversion.invert) {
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
        if (contrastPercent > 0) {
            val gain = 1f + MAX_CONTRAST_GAIN * contrastPercent / IconTweaks.MAX_CONTRAST_PERCENT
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

    fun glyphOf(source: Bitmap, contrastPercent: Int): Bitmap = glyphOf(
        source,
        GlyphExtractionOptions(
            contrast = contrastPercent.coerceIn(0, IconTweaks.MAX_CONTRAST_PERCENT).toFloat() /
                IconTweaks.MAX_CONTRAST_PERCENT,
        ),
    )

    fun glyphOf(source: Bitmap, options: GlyphExtractionOptions): Bitmap {
        val working = workingBitmap(source)
        val alpha = DerivedGlyphExtractor.fromLegacy(
            pixelsOf(working),
            working.width,
            working.height,
            options,
        )
        return scaledGlyph(alpha, working.width, working.height, source.width, source.height)
    }

    fun glyphIsUsable(glyph: Bitmap): Boolean {
        val working = workingBitmap(glyph)
        val pixels = pixelsOf(working)
        val alpha = FloatArray(pixels.size) { ((pixels[it] ushr 24) and 0xFF) / CHANNEL_MAX.toFloat() }
        return DerivedGlyphExtractor.isUsable(alpha, working.width, working.height)
    }

    fun tonalGlyphOf(colour: Bitmap, safeZone: GlyphSafeZone): Bitmap? {
        val working = workingBitmap(colour)
        val alpha = TonalGlyphExtractor.alpha(pixelsOf(working), working.width, working.height) ?: return null
        val normalized = GlyphNormalizer.normalize(
            alpha,
            working.width,
            working.height,
            safeZone = safeZone,
        )
        return scaledGlyph(normalized, working.width, working.height, colour.width, colour.height)
    }

    fun glyphFromForeground(source: Bitmap): Bitmap? =
        glyphFromForeground(source, GlyphExtractionOptions())

    fun glyphFromForeground(source: Bitmap, options: GlyphExtractionOptions): Bitmap? {
        val working = workingBitmap(source)
        val alpha = DerivedGlyphExtractor.fromForeground(
            pixelsOf(working),
            working.width,
            working.height,
            options,
        ) ?: return null
        return scaledGlyph(alpha, working.width, working.height, source.width, source.height)
    }

    fun glyphFromPlatedForeground(layer: Bitmap, options: GlyphExtractionOptions): Bitmap? {
        val working = workingBitmap(layer)
        val alpha = DerivedGlyphExtractor.fromPlatedForeground(
            pixelsOf(working),
            working.width,
            working.height,
            options,
        ) ?: return null
        return scaledGlyph(alpha, working.width, working.height, layer.width, layer.height)
    }

    fun resizeGlyph(source: Bitmap, conversion: IconConversion, safeZone: GlyphSafeZone): Bitmap {
        if (conversion.outlinePercent == 0 &&
            conversion.glyphScalePercent == IconConversion.DEFAULT_GLYPH_SCALE_PERCENT
        ) {
            return source
        }
        val working = workingBitmap(source)
        val pixels = pixelsOf(working)
        var alpha = FloatArray(pixels.size) { ((pixels[it] ushr 24) and 0xFF) / CHANNEL_MAX.toFloat() }
        if (conversion.outlinePercent > 0) {
            val radius = maxOf(
                1,
                (conversion.outlinePercent.toFloat() / IconConversion.MAX_OUTLINE_PERCENT * 3).toInt(),
            )
            alpha = GlyphNormalizer.dilate(alpha, working.width, working.height, radius)
        }
        alpha = GlyphNormalizer.normalize(
            alpha,
            working.width,
            working.height,
            glyphScalePercent = conversion.glyphScalePercent,
            safeZone = safeZone,
        )
        return scaledGlyph(alpha, working.width, working.height, source.width, source.height)
    }

    fun invertGlyph(source: Bitmap, conversion: IconConversion, safeZone: GlyphSafeZone): Bitmap {
        val working = workingBitmap(source)
        val pixels = pixelsOf(working)
        val alpha = FloatArray(pixels.size) { ((pixels[it] ushr 24) and 0xFF) / CHANNEL_MAX.toFloat() }
        val inverted = GlyphNormalizer.normalize(
            GlyphInversion.invert(alpha, working.width, working.height),
            working.width,
            working.height,
            glyphScalePercent = conversion.glyphScalePercent,
            safeZone = safeZone,
        )
        return scaledGlyph(inverted, working.width, working.height, source.width, source.height)
    }

    private fun workingBitmap(source: Bitmap): Bitmap =
        if (source.width <= WORKING_SIZE && source.height <= WORKING_SIZE) {
            source
        } else {
            source.scale(WORKING_SIZE, WORKING_SIZE, true)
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
            glyph.scale(outWidth, outHeight, true)
        }
    }
}
