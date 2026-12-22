package dev.sebesta.dastlauncher.data.media

import android.graphics.Bitmap
import androidx.core.graphics.scale
import kotlin.math.max
import kotlin.math.roundToInt

internal object CardArtwork {
    const val LONGEST_SIDE_PX = 320

    fun of(source: Bitmap): Bitmap {
        var current = source
        while (longestSide(current) > LONGEST_SIDE_PX) {
            val factor = max(LONGEST_SIDE_PX.toFloat() / longestSide(current), HALF)
            current = current.scale(scaled(current.width, factor), scaled(current.height, factor))
        }
        return current
    }

    private fun longestSide(bitmap: Bitmap): Int = max(bitmap.width, bitmap.height)

    private fun scaled(side: Int, factor: Float): Int = (side * factor).roundToInt().coerceAtLeast(1)

    private const val HALF = 0.5f
}
