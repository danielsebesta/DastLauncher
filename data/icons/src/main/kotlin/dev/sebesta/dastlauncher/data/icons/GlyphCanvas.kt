package dev.sebesta.dastlauncher.data.icons

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.core.graphics.createBitmap
import androidx.core.graphics.withSave
import dev.sebesta.dastlauncher.data.icons.conversion.GlyphNormalizer

private const val CHANNEL_MAX = 255f
private const val ALPHA_SHIFT = 24
private const val CHANNEL_MASK = 0xFF

internal object GlyphCanvas {
    fun normalized(sizePx: Int, safeZoneFraction: Float, draw: (Canvas) -> Unit): Bitmap {
        val first = createBitmap(sizePx, sizePx)
        draw(Canvas(first))
        val pixels = IntArray(sizePx * sizePx)
        first.getPixels(pixels, 0, sizePx, 0, 0, sizePx, sizePx)
        val alpha = FloatArray(pixels.size) { ((pixels[it] ushr ALPHA_SHIFT) and CHANNEL_MASK) / CHANNEL_MAX }
        val measure = GlyphNormalizer.measure(alpha, sizePx, sizePx)
        if (measure.isEmpty) return first
        val scale = GlyphNormalizer.scaleFor(measure, sizePx, safeZoneFraction = safeZoneFraction)
        val boxCentreX = (measure.left + measure.right + 1) / 2f
        val boxCentreY = (measure.top + measure.bottom + 1) / 2f
        val output = createBitmap(sizePx, sizePx)
        Canvas(output).withSave {
            translate(sizePx / 2f, sizePx / 2f)
            scale(scale, scale)
            translate(-boxCentreX, -boxCentreY)
            draw(this)
        }
        return output
    }
}
