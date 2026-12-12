package dev.sebesta.dastlauncher.data.usage

/**
 * Usage levels: each level is roughly a doubling of use. Level 0 is a score below 1, level 1 is 1 to below 3,
 * level 2 is 3 to below 7, level 3 is 7 to below 15, level 4 is 15 to below 31, level 5 is 31 and above.
 */
object UsageLevel {
    const val MAX = 5

    /** The lowest level of a favourite app or a starred contact. */
    const val FAVOURITE_FLOOR = 1

    private val lowerBounds = doubleArrayOf(1.0, 3.0, 7.0, 15.0, 31.0)

    fun fromScore(score: Double): Int {
        var level = 0
        while (level < lowerBounds.size && score >= lowerBounds[level]) level++
        return level
    }
}
