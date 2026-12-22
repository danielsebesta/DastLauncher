package dev.sebesta.dastlauncher.data.media

import android.graphics.Rect
import kotlin.math.abs
import kotlin.math.roundToInt

internal object BlackBars {
    private const val DARKEST_CONTENT = 32
    private const val BAR_SHARE = 0.98f
    private const val EDGE_SHARE = 0.5f
    private const val MIN_BAR = 0.03f
    private const val MAX_BAR = 0.4f
    private const val MAX_DIFFERENCE = 0.03f
    private const val SOFT_EDGE = 2
    private const val CHANNEL = 0xFF
    private const val RED_SHIFT = 16
    private const val GREEN_SHIFT = 8

    fun contentOf(pixels: IntArray, width: Int, height: Int): Rect? {
        val rows = Lines(height, width) { line, at -> pixels[line * width + at] }.insets()
        val columns = Lines(width, height) { line, at -> pixels[at * width + line] }.insets()
        if (rows == null && columns == null) return null
        return Rect(columns?.first ?: 0, rows?.first ?: 0, width - (columns?.last ?: 0), height - (rows?.last ?: 0))
    }

    private data class Insets(val first: Int, val last: Int)

    private class Lines(val count: Int, val length: Int, val pixel: (line: Int, at: Int) -> Int) {
        fun insets(): Insets? {
            val first = barFrom(0, step = 1)
            val last = barFrom(count - 1, step = -1)
            val allowed = (count * MIN_BAR).roundToInt().coerceAtLeast(1)..(count * MAX_BAR).roundToInt()
            val fits = first in allowed && last in allowed && abs(first - last) <= count * MAX_DIFFERENCE + 1
            if (!fits || !startsSharply(first, step = 1) || !startsSharply(count - 1 - last, step = -1)) return null
            return Insets(first + 1, last + 1)
        }

        private fun barFrom(start: Int, step: Int): Int {
            var size = 0
            while (size < count && darkShare(start + size * step) >= BAR_SHARE) size++
            return size
        }

        private fun startsSharply(line: Int, step: Int): Boolean =
            (0..SOFT_EDGE).any { darkShare((line + it * step).coerceIn(0, count - 1)) <= EDGE_SHARE }

        private fun darkShare(line: Int): Float = (0 until length).count { isDark(pixel(line, it)) } / length.toFloat()

        private fun isDark(colour: Int): Boolean = maxOf(
            colour shr RED_SHIFT and CHANNEL,
            colour shr GREEN_SHIFT and CHANNEL,
            colour and CHANNEL,
        ) < DARKEST_CONTENT
    }
}
