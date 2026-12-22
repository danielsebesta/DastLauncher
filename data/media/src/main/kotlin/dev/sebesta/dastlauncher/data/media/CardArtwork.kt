package dev.sebesta.dastlauncher.data.media

import android.graphics.Bitmap
import android.graphics.Rect
import androidx.core.graphics.scale
import kotlin.math.max
import kotlin.math.roundToInt

internal object CardArtwork {
    const val LONGEST_SIDE_PX = 320

    fun of(source: Bitmap): Bitmap {
        val shrunk = shrink(source)
        val content = contentOf(shrunk) ?: return shrunk
        return Bitmap.createBitmap(shrunk, content.left, content.top, content.width(), content.height())
    }

    private fun shrink(source: Bitmap): Bitmap {
        var current = source
        while (longestSide(current) > LONGEST_SIDE_PX) {
            val factor = max(LONGEST_SIDE_PX.toFloat() / longestSide(current), HALF)
            current = current.scale(scaled(current.width, factor), scaled(current.height, factor))
        }
        return current
    }

    private fun contentOf(bitmap: Bitmap): Rect? {
        if (bitmap.config == Bitmap.Config.HARDWARE) return null
        val pixels = IntArray(bitmap.width * bitmap.height)
        bitmap.getPixels(pixels, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height)
        return BlackBars.contentOf(pixels, bitmap.width, bitmap.height)
    }

    private fun longestSide(bitmap: Bitmap): Int = max(bitmap.width, bitmap.height)

    private fun scaled(side: Int, factor: Float): Int = (side * factor).roundToInt().coerceAtLeast(1)

    private const val HALF = 0.5f
}
