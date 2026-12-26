package dev.sebesta.dastlauncher.data.icons

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.drawable.Drawable
import androidx.core.graphics.createBitmap
import androidx.core.graphics.withClip
import kotlin.math.roundToInt

internal object MaskableIconRenderer {
    fun render(drawable: Drawable, sizePx: Int): Bitmap? {
        if (sizePx <= 0) return null
        val bitmap = createBitmap(sizePx, sizePx)
        val canvas = Canvas(bitmap)
        if (drawable is AdaptiveIconDrawable) {
            drawAdaptiveFullBleed(canvas, drawable, sizePx)
        } else {
            drawable.setBounds(0, 0, sizePx, sizePx)
            drawable.draw(canvas)
        }
        return bitmap
    }

    private fun drawAdaptiveFullBleed(canvas: Canvas, drawable: AdaptiveIconDrawable, sizePx: Int) {
        val overhang = (sizePx * AdaptiveIconDrawable.getExtraInsetFraction()).roundToInt()
        canvas.withClip(0, 0, sizePx, sizePx) {
            listOfNotNull(drawable.background, drawable.foreground).forEach { layer ->
                layer.setBounds(-overhang, -overhang, sizePx + overhang, sizePx + overhang)
                layer.draw(this)
            }
        }
    }
}
