package dev.sebesta.dastlauncher.data.notifications

import android.content.ContentResolver
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.ImageDecoder
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.graphics.drawable.Icon
import android.net.Uri
import androidx.core.graphics.createBitmap
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.IOException
import javax.inject.Inject
import kotlin.math.min
import kotlin.math.roundToInt

internal class NotificationPictureDecoder @Inject constructor(@ApplicationContext private val context: Context) {
    fun decode(icon: Icon, sizePx: Int): Bitmap? = safely {
        when (icon.type) {
            Icon.TYPE_URI, Icon.TYPE_URI_ADAPTIVE_BITMAP -> decodeUri(icon.uri, sizePx)
            else -> icon.loadDrawable(context)?.let { squareOf(it, sizePx) }
        }
    }

    fun decode(drawable: Drawable, sizePx: Int): Bitmap? = safely { squareOf(drawable, sizePx) }

    @Suppress("TooGenericExceptionCaught")
    private inline fun safely(decode: () -> Bitmap?): Bitmap? = try {
        decode()
    } catch (_: IOException) {
        null
    } catch (_: RuntimeException) {
        null
    } catch (_: OutOfMemoryError) {
        null
    }

    private fun decodeUri(uri: Uri, sizePx: Int): Bitmap? {
        if (uri.scheme != ContentResolver.SCHEME_CONTENT) return null
        val source = ImageDecoder.createSource(context.contentResolver, uri)
        val decoded = ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            val scale = sizePx.toFloat() / min(info.size.width, info.size.height)
            if (scale < 1f) {
                decoder.setTargetSize(scaled(info.size.width, scale), scaled(info.size.height, scale))
            }
        }
        return centreSquare(decoded, sizePx)
    }

    private fun squareOf(drawable: Drawable, sizePx: Int): Bitmap = when (drawable) {
        is BitmapDrawable -> centreSquare(drawable.bitmap, sizePx)
        is AdaptiveIconDrawable -> fullBleed(drawable, sizePx)
        else -> drawn(sizePx) { drawable.drawWithin(it, Rect(0, 0, sizePx, sizePx)) }
    }

    private fun centreSquare(source: Bitmap, sizePx: Int): Bitmap {
        val readable = if (source.config == Bitmap.Config.HARDWARE) {
            source.copy(Bitmap.Config.ARGB_8888, false)
        } else {
            source
        }
        val side = min(readable.width, readable.height)
        val left = (readable.width - side) / 2
        val top = (readable.height - side) / 2
        val target = min(side, sizePx)
        return drawn(target) { canvas ->
            canvas.drawBitmap(
                readable,
                Rect(left, top, left + side, top + side),
                Rect(0, 0, target, target),
                Paint(Paint.FILTER_BITMAP_FLAG or Paint.ANTI_ALIAS_FLAG),
            )
        }
    }

    private fun fullBleed(icon: AdaptiveIconDrawable, sizePx: Int): Bitmap = drawn(sizePx) { canvas ->
        val outset = (sizePx * AdaptiveIconDrawable.getExtraInsetFraction()).roundToInt()
        val bounds = Rect(-outset, -outset, sizePx + outset, sizePx + outset)
        icon.background?.drawWithin(canvas, bounds)
        icon.foreground?.drawWithin(canvas, bounds)
    }

    private fun Drawable.drawWithin(canvas: Canvas, area: Rect) {
        bounds = area
        draw(canvas)
    }

    private inline fun drawn(sizePx: Int, draw: (Canvas) -> Unit): Bitmap =
        createBitmap(sizePx, sizePx).also { draw(Canvas(it)) }

    private fun scaled(side: Int, scale: Float): Int = (side * scale).roundToInt().coerceAtLeast(1)
}
