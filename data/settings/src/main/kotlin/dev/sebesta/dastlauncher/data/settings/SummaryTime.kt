package dev.sebesta.dastlauncher.data.settings

import java.util.Locale

data class SummaryTime(val hour: Int, val minute: Int) : Comparable<SummaryTime> {
    init {
        require(hour in 0 until HOURS_PER_DAY && minute in 0 until MINUTES_PER_HOUR) { "Not a time of day" }
    }

    val minutesOfDay: Int get() = hour * MINUTES_PER_HOUR + minute

    fun format(): String = String.format(Locale.ROOT, "%02d:%02d", hour, minute)

    override fun compareTo(other: SummaryTime): Int = minutesOfDay.compareTo(other.minutesOfDay)

    companion object {
        private const val HOURS_PER_DAY = 24
        private const val MINUTES_PER_HOUR = 60

        fun parse(text: String): SummaryTime? {
            val parts = text.trim().split(':')
            if (parts.size != 2) return null
            val hour = parts[0].toIntOrNull() ?: return null
            val minute = parts[1].toIntOrNull() ?: return null
            if (parts[1].length != 2 || hour !in 0 until HOURS_PER_DAY || minute !in 0 until MINUTES_PER_HOUR) {
                return null
            }
            return SummaryTime(hour, minute)
        }
    }
}
