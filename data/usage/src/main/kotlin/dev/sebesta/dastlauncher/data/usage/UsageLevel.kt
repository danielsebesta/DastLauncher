package dev.sebesta.dastlauncher.data.usage

object UsageLevel {
    const val MAX = 5

    const val FAVOURITE_FLOOR = 1

    private val lowerBounds = doubleArrayOf(1.0, 3.0, 7.0, 15.0, 31.0)

    fun fromScore(score: Double): Int {
        var level = 0
        while (level < lowerBounds.size && score >= lowerBounds[level]) level++
        return level
    }
}
