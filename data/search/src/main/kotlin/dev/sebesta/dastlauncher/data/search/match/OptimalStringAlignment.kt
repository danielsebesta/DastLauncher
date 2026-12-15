package dev.sebesta.dastlauncher.data.search.match

import kotlin.math.min

/**
 * The Damerau-Levenshtein distance of the optimal string alignment variant: how many insertions, deletions,
 * substitutions and swaps of two neighbouring characters turn [a] into the stretch of [b] at [bFrom].
 *
 * The distance is bounded: once no alignment can stay within [limit] the search stops and answers [limit] + 1, so a
 * name that is far from the text costs almost nothing. That keeps a keystroke over hundreds of names cheap.
 */
internal object OptimalStringAlignment {
    fun distance(a: String, b: String, bFrom: Int = 0, bLength: Int = b.length - bFrom, limit: Int): Int {
        val width = a.length
        val height = bLength
        if (maxOf(width, height) - min(width, height) > limit) return limit + 1
        if (width == 0 || height == 0) return atMost(maxOf(width, height), limit)
        val rows = Rows(height)
        for (i in 1..width) {
            if (rows.fill(a, b, bFrom, i, limit)) return limit + 1
        }
        return atMost(rows.last(), limit)
    }

    private fun atMost(distance: Int, limit: Int): Int = if (distance <= limit) distance else limit + 1

    /** Three rows of the table, reused for each character of [a]: the row before the last, the last and the next. */
    private class Rows(height: Int) {
        private val beforePrevious = IntArray(height + 1)
        private val previous = IntArray(height + 1) { it }
        private val current = IntArray(height + 1)

        private var height = height

        fun last(): Int = previous[height]

        /** Fills the row for the [i]th character of [a]; answers true when the row already needs more than [limit]. */
        fun fill(a: String, b: String, bFrom: Int, i: Int, limit: Int): Boolean {
            current[0] = i
            var rowMinimum = i
            for (j in 1..height) {
                val cost = costAt(a, b, bFrom, i, j)
                current[j] = cost
                rowMinimum = min(rowMinimum, cost)
            }
            System.arraycopy(previous, 0, beforePrevious, 0, height + 1)
            System.arraycopy(current, 0, previous, 0, height + 1)
            return rowMinimum > limit
        }

        private fun costAt(a: String, b: String, bFrom: Int, i: Int, j: Int): Int {
            val same = a[i - 1] == b[bFrom + j - 1]
            val plain = minOf(current[j - 1] + 1, previous[j] + 1, previous[j - 1] + if (same) 0 else 1)
            return if (isSwap(a, b, bFrom, i, j)) min(plain, beforePrevious[j - 2] + 1) else plain
        }

        private fun isSwap(a: String, b: String, bFrom: Int, i: Int, j: Int): Boolean {
            if (i < 2 || j < 2) return false
            val here = a[i - 2] == b[bFrom + j - 1]
            val there = a[i - 1] == b[bFrom + j - 2]
            return here && there
        }
    }
}
