package dev.sebesta.dastlauncher.data.icons

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.ColorFilter
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.Rect
import android.graphics.drawable.Drawable
import androidx.core.graphics.createBitmap
import kotlin.math.max
import kotlin.math.roundToInt

private const val MAX_SIZE_PX = 512
private const val FALLBACK_SIZE_PX = 192

/**
 * Builds the picture a pack describes with its `iconback`, `iconmask`, `iconupon` and `scale` elements: the
 * background plate, masked when the pack gives a mask, with the overlay scaled over it. Only a fallback for when the
 * drawable an item names cannot be loaded; null when neither plate nor overlay can be loaded either.
 */
internal object ComposedPackDrawable {
    fun create(
        platform: IconPackPlatform,
        packPackage: String,
        composition: PackComposition,
        densityDpi: Int,
    ): Drawable? {
        val back = composition.back.firstNotNullOfOrNull { platform.loadDrawable(packPackage, it, densityDpi) }
        val upon = composition.upon?.let { platform.loadDrawable(packPackage, it, densityDpi) }
        if (back == null && upon == null) return null
        val mask = composition.mask?.let { platform.loadDrawable(packPackage, it, densityDpi) }

        val width = measuredSize(back?.intrinsicWidth ?: 0, upon?.intrinsicWidth ?: 0)
        val height = measuredSize(back?.intrinsicHeight ?: 0, upon?.intrinsicHeight ?: 0)
        val bitmap = createBitmap(width, height)
        val canvas = Canvas(bitmap)
        val bounds = Rect(0, 0, width, height)
        if (back != null) {
            back.bounds = bounds
            back.draw(canvas)
            if (mask != null) applyMask(canvas, mask, bounds)
        }
        if (upon != null) drawUpon(canvas, upon, bounds, composition.scale ?: 1f)
        return BitmapAsDrawable(bitmap)
    }

    /** A composed bitmap as a drawable, sized by the bitmap itself; no Resources are involved anywhere here. */
    private class BitmapAsDrawable(private val bitmap: Bitmap) : Drawable() {
        private val paint = Paint()

        override fun draw(canvas: Canvas) {
            canvas.drawBitmap(bitmap, null, bounds, paint)
        }

        override fun setAlpha(alpha: Int) {
            paint.alpha = alpha
        }

        override fun setColorFilter(colorFilter: ColorFilter?) {
            paint.colorFilter = colorFilter
        }

        override fun getOpacity(): Int = PixelFormat.TRANSLUCENT

        override fun getIntrinsicWidth(): Int = bitmap.width

        override fun getIntrinsicHeight(): Int = bitmap.height
    }

    private fun measuredSize(backSize: Int, uponSize: Int): Int =
        max(backSize, uponSize).coerceIn(1, MAX_SIZE_PX).takeIf { it > 1 } ?: FALLBACK_SIZE_PX

    private fun drawUpon(canvas: Canvas, upon: Drawable, bounds: Rect, scale: Float) {
        val uponWidth = (bounds.width() * scale).roundToInt().coerceAtLeast(1)
        val uponHeight = (bounds.height() * scale).roundToInt().coerceAtLeast(1)
        val left = (bounds.width() - uponWidth) / 2
        val top = (bounds.height() - uponHeight) / 2
        upon.bounds = Rect(left, top, left + uponWidth, top + uponHeight)
        upon.draw(canvas)
    }

    private fun applyMask(canvas: Canvas, mask: Drawable, bounds: Rect) {
        val maskBitmap: Bitmap = createBitmap(bounds.width(), bounds.height())
        val maskCanvas = Canvas(maskBitmap)
        mask.bounds = bounds
        mask.draw(maskCanvas)
        val paint = Paint().apply { xfermode = PorterDuffXfermode(PorterDuff.Mode.DST_IN) }
        canvas.drawBitmap(maskBitmap, null, bounds, paint)
    }
}
