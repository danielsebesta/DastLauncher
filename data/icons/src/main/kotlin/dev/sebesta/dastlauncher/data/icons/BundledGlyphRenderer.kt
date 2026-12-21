package dev.sebesta.dastlauncher.data.icons

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.Typeface
import androidx.core.graphics.createBitmap

internal object BundledGlyphRenderer {
    private const val MIN_SCALE_PERCENT = 50
    private const val MAX_SCALE_PERCENT = 150
    private const val SYMBOL_SCALE = 0.65f
    private const val MONOGRAM_SCALE = 0.45f
    private const val MONOGRAM_PAIR_SCALE = 0.36f
    private const val RING_INSET_FRACTION = 0.30f
    private const val MATERIAL_SYMBOL_VARIATION = "'FILL' 1, 'wght' 400, 'GRAD' 0, 'opsz' 24"

    fun renderBundledSymbol(
        typeface: Typeface,
        codepoint: Int,
        tintArgb: Int,
        sizePx: Int,
        glyphScalePercent: Int = 100,
    ): RenderedIcon {
        val bitmap = createBitmap(sizePx, sizePx)
        drawGlyph(
            Canvas(bitmap),
            typeface,
            String(Character.toChars(codepoint)),
            tintArgb,
            sizePx,
            scale = SYMBOL_SCALE * glyphScalePercent.coerceIn(MIN_SCALE_PERCENT, MAX_SCALE_PERCENT) / 100f,
        )
        return RenderedIcon(bitmap, AppIconKind.Symbol)
    }

    fun renderBundledMonogram(
        typeface: Typeface,
        text: String,
        tintArgb: Int,
        sizePx: Int,
        ring: Boolean = false,
        glyphScalePercent: Int = 100,
    ): RenderedIcon {
        val bitmap = createBitmap(sizePx, sizePx)
        if (ring) {
            drawRing(Canvas(bitmap), tintArgb, sizePx)
        } else {
            val base = if (text.length == 1) MONOGRAM_SCALE else MONOGRAM_PAIR_SCALE
            val scale = base * glyphScalePercent.coerceIn(MIN_SCALE_PERCENT, MAX_SCALE_PERCENT) / 100f
            drawGlyph(Canvas(bitmap), typeface, text, tintArgb, sizePx, scale = scale)
        }
        return RenderedIcon(bitmap, AppIconKind.Monogram)
    }

    private fun drawRing(canvas: Canvas, tintArgb: Int, sizePx: Int) {
        val inset = sizePx * RING_INSET_FRACTION
        val stroke = sizePx * 0.045f
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = tintArgb
            style = Paint.Style.STROKE
            strokeWidth = stroke
        }
        canvas.drawCircle(sizePx / 2f, sizePx / 2f, sizePx / 2f - inset, paint)
    }

    private fun drawGlyph(
        canvas: Canvas,
        typeface: Typeface,
        text: String,
        tintArgb: Int,
        sizePx: Int,
        scale: Float,
    ) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = tintArgb
            this.typeface = typeface
            textSize = sizePx * scale
            textAlign = Paint.Align.CENTER
            fontVariationSettings = MATERIAL_SYMBOL_VARIATION
        }
        val bounds = Rect()
        paint.getTextBounds(text, 0, text.length, bounds)
        val x = sizePx / 2f
        val y = sizePx / 2f - bounds.exactCenterY()
        canvas.drawText(text, x, y, paint)
    }
}
