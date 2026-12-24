package dev.sebesta.dastlauncher.data.icons.conversion

import kotlin.math.hypot
import kotlin.math.min

internal object GlyphInversion {
    private const val COVERED = 0.5f
    private const val PIXEL_CENTRE = 0.5f
    private const val HOLES_WORTH_SHOWING = 0.15f
    private const val BADGE_RADIUS_SHARE = 0.48f
    private const val SOFT_EDGE = 2

    fun invert(alpha: FloatArray, width: Int, height: Int): FloatArray {
        val outside = reachedFromTheEdge(alpha, width, height)
        val holes = FloatArray(alpha.size) { if (touches(outside, it, width, height)) 0f else 1f - alpha[it] }
        val drawn = alpha.count { it > COVERED }
        val opened = holes.count { it > COVERED }
        return if (opened > drawn * HOLES_WORTH_SHOWING) holes else cutOutOfABadge(alpha, width, height)
    }

    private fun touches(outside: BooleanArray, index: Int, width: Int, height: Int): Boolean {
        val columns = (index % width - SOFT_EDGE).coerceAtLeast(0)..(index % width + SOFT_EDGE).coerceAtMost(width - 1)
        val rows = (index / width - SOFT_EDGE).coerceAtLeast(0)..(index / width + SOFT_EDGE).coerceAtMost(height - 1)
        return rows.any { y -> columns.any { x -> outside[y * width + x] } }
    }

    private fun cutOutOfABadge(alpha: FloatArray, width: Int, height: Int): FloatArray {
        val radius = min(width, height) * BADGE_RADIUS_SHARE
        return FloatArray(alpha.size) { index ->
            val fromCentre =
                hypot(index % width + PIXEL_CENTRE - width / 2f, index / width + PIXEL_CENTRE - height / 2f)
            (radius - fromCentre + PIXEL_CENTRE).coerceIn(0f, 1f) * (1f - alpha[index])
        }
    }

    private fun reachedFromTheEdge(alpha: FloatArray, width: Int, height: Int): BooleanArray {
        val reached = BooleanArray(alpha.size)
        val queue = ArrayDeque<Int>()
        fun visit(x: Int, y: Int) {
            if (x !in 0 until width || y !in 0 until height) return
            val index = y * width + x
            if (reached[index] || alpha[index] > COVERED) return
            reached[index] = true
            queue += index
        }
        for (x in 0 until width) {
            visit(x, 0)
            visit(x, height - 1)
        }
        for (y in 0 until height) {
            visit(0, y)
            visit(width - 1, y)
        }
        while (queue.isNotEmpty()) {
            val index = queue.removeFirst()
            val x = index % width
            val y = index / width
            visit(x - 1, y)
            visit(x + 1, y)
            visit(x, y - 1)
            visit(x, y + 1)
        }
        return reached
    }
}
