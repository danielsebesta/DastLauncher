package dev.sebesta.dastlauncher.data.shortcuts

import android.graphics.Bitmap
import android.graphics.BitmapShader
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.Shader
import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.drawable.Drawable
import androidx.core.graphics.createBitmap

/**
 * Draws a shortcut icon as a circle [sizePx] wide, the shape people and conversation shortcuts use.
 *
 * An adaptive icon is drawn from its layers, not through the system mask, so a contact photo fills the whole circle
 * whatever mask the device uses. Its layers are 108 units with the visible 72 in the middle, so they are spread a
 * quarter of the size past each edge.
 */
internal fun Drawable.toCircleBitmap(sizePx: Int): Bitmap {
    val square = createBitmap(sizePx, sizePx)
    val canvas = Canvas(square)
    if (this is AdaptiveIconDrawable) {
        val spread = sizePx / ADAPTIVE_SPREAD_DIVISOR
        val bounds = Rect(-spread, -spread, sizePx + spread, sizePx + spread)
        listOfNotNull(background, foreground).forEach { layer ->
            layer.bounds = bounds
            layer.draw(canvas)
        }
    } else {
        setBounds(0, 0, sizePx, sizePx)
        draw(canvas)
    }
    val circle = createBitmap(sizePx, sizePx)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader = BitmapShader(square, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP)
    }
    val radius = sizePx / 2f
    Canvas(circle).drawCircle(radius, radius, radius, paint)
    square.recycle()
    return circle
}

private const val ADAPTIVE_SPREAD_DIVISOR = 4
