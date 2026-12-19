package dev.sebesta.dastlauncher.data.icons

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import androidx.core.graphics.createBitmap
import androidx.core.graphics.scale
import dev.sebesta.dastlauncher.data.icons.conversion.GlyphNormalizer
import dev.sebesta.dastlauncher.data.icons.conversion.IconConversion
import dev.sebesta.dastlauncher.data.settings.IconTweaks

private const val CHANNEL_MAX = 255
private const val MID_GREY = 128f
private const val MAX_CONTRAST_GAIN = 0.8f
private const val WORKING_SIZE = 96

/** Reworks a drawn icon: a tinted glyph cut out of a colour icon, a contrast boost and inverted colours. */
@Suppress("TooManyFunctions")
internal object IconTweakRenderer {
    /** Whether [tweaks] change how a colour icon looks once it is drawn. */
    fun changesColour(tweaks: IconTweaks): Boolean = tweaks.contrastPercent > 0 || tweaks.invert

    /**
     * The contrast one icon renders with: its own conversion override when set, else the global tweak.
     * The same resolved value feeds the colour recolour and the glyph extraction, so the live preview
     * and the list can never disagree about what a contrast value means.
     */
    fun resolvedContrastPercent(tweaks: IconTweaks, conversion: IconConversion): Int =
        (conversion.contrastPercent ?: tweaks.contrastPercent)
            .coerceIn(0, IconConversion.MAX_CONTRAST_PERCENT)

    /** Whether one icon's colour rendering changes, global tweaks and its conversion together. */
    fun changesColour(tweaks: IconTweaks, conversion: IconConversion): Boolean =
        resolvedContrastPercent(tweaks, conversion) > 0 || tweaks.invert || conversion.invert

    /** A copy of [source] with contrast pushed apart and, when asked, light and dark swapped. */
    fun recolour(source: Bitmap, tweaks: IconTweaks): Bitmap =
        recolour(source, tweaks, IconConversion.NEUTRAL)

    /**
     * [recolour] for one icon: the conversion's contrast override replaces the global value and either
     * inversion switch swaps light and dark (both together cancel out, as two swaps would).
     */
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

    /**
     * A white glyph extracted from a colour icon, which the screen tints. Extraction runs on a
     * 96x96 working bitmap in [DerivedGlyphExtractor]; [contrastPercent] tightens the soft edge.
     */
    fun glyphOf(source: Bitmap, contrastPercent: Int): Bitmap = glyphOf(
        source,
        GlyphExtractionOptions(
            contrast = contrastPercent.coerceIn(0, IconTweaks.MAX_CONTRAST_PERCENT).toFloat() /
                IconTweaks.MAX_CONTRAST_PERCENT,
        ),
    )

    /** [glyphOf] with one icon's extraction options: tolerance, polarity, outline, size, safe zone. */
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

    /** Whether a glyph bitmap reads as a glyph; see [DerivedGlyphExtractor.isUsable]. */
    fun glyphIsUsable(glyph: Bitmap): Boolean {
        val working = workingBitmap(glyph)
        val pixels = pixelsOf(working)
        val alpha = FloatArray(pixels.size) { ((pixels[it] ushr 24) and 0xFF) / CHANNEL_MAX.toFloat() }
        return DerivedGlyphExtractor.isUsable(alpha)
    }

    /**
     * A white glyph from an adaptive foreground alone, or null when the foreground is opaque
     * to its border and the composed icon must go through [glyphOf] instead.
     */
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

    /**
     * A glyph that already exists (a monochrome layer, a themed pack drawable) with the per-icon
     * outline and size applied: the alpha mask is dilated, then optically normalised into the shape's
     * safe zone, so a hand-set size means the same on every glyph source.
     */
    fun resizeGlyph(source: Bitmap, conversion: IconConversion, safeZoneFraction: Float): Bitmap {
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
            safeZoneFraction = safeZoneFraction,
        )
        return scaledGlyph(alpha, working.width, working.height, source.width, source.height)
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
