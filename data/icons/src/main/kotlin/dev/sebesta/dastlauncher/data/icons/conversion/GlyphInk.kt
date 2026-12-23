package dev.sebesta.dastlauncher.data.icons.conversion

import kotlin.math.hypot
import kotlin.math.max

internal class GlyphInk private constructor(
    private val left: Int,
    private val top: Int,
    private val right: Int,
    private val bottom: Int,
    val boxCoverage: Float,
    val reach: Float,
) {
    val boxSide: Float get() = max(right - left + 1, bottom - top + 1).toFloat()
    val centreX: Float get() = (left + right + 1) / 2f
    val centreY: Float get() = (top + bottom + 1) / 2f

    fun withoutLeftovers(alpha: FloatArray, width: Int): FloatArray = FloatArray(alpha.size) { index ->
        val inBox = index % width in left - 1..right + 1 && index / width in top - 1..bottom + 1
        if (inBox) alpha[index] else 0f
    }

    companion object {
        private const val INK_SHARE = 0.25f
        private const val FAINTEST_PEAK = 0.06f
        private const val COVERED_SHARE = 0.5f
        private const val SPECK_SHARE = 0.0003f

        fun of(alpha: FloatArray, width: Int, height: Int): GlyphInk? {
            val peak = alpha.maxOrNull() ?: return null
            if (peak < FAINTEST_PEAK) return null
            val threshold = peak * INK_SHARE
            val ink = withoutSpecks(BooleanArray(alpha.size) { alpha[it] >= threshold }, width, height)
            var left = width
            var top = height
            var right = -1
            var bottom = -1
            ink.forEachIndexed { index, inked ->
                if (inked) {
                    left = minOf(left, index % width)
                    top = minOf(top, index / width)
                    right = maxOf(right, index % width)
                    bottom = maxOf(bottom, index / width)
                }
            }
            if (right < left) return null
            val centreX = (left + right + 1) / 2f
            val centreY = (top + bottom + 1) / 2f
            var reach = 0f
            var covered = 0
            for (index in ink.indices) {
                if (!ink[index]) continue
                val x = index % width
                val y = index / width
                reach = maxOf(reach, hypot(farSide(x, centreX), farSide(y, centreY)))
                if (alpha[index] > peak * COVERED_SHARE) covered++
            }
            val boxArea = (right - left + 1) * (bottom - top + 1)
            return GlyphInk(left, top, right, bottom, covered.toFloat() / boxArea, reach)
        }

        private fun farSide(pixel: Int, centre: Float): Float = maxOf(centre - pixel, pixel + 1 - centre)

        private fun withoutSpecks(ink: BooleanArray, width: Int, height: Int): BooleanArray {
            val speck = (ink.size * SPECK_SHARE).toInt().coerceAtLeast(1)
            val kept = BooleanArray(ink.size)
            val visited = BooleanArray(ink.size)
            val queue = IntArray(ink.size)
            for (start in ink.indices) {
                if (!ink[start] || visited[start]) continue
                var size = 0
                queue[size++] = start
                visited[start] = true
                var next = 0
                while (next < size) {
                    val index = queue[next++]
                    forEachNeighbour(index, width, height) { neighbour ->
                        if (ink[neighbour] && !visited[neighbour]) {
                            visited[neighbour] = true
                            queue[size++] = neighbour
                        }
                    }
                }
                if (size > speck) for (member in 0 until size) kept[queue[member]] = true
            }
            return if (kept.any { it }) kept else ink
        }

        private inline fun forEachNeighbour(index: Int, width: Int, height: Int, visit: (Int) -> Unit) {
            val x = index % width
            val y = index / width
            for (row in maxOf(0, y - 1)..minOf(height - 1, y + 1)) {
                for (column in maxOf(0, x - 1)..minOf(width - 1, x + 1)) visit(row * width + column)
            }
        }
    }
}
