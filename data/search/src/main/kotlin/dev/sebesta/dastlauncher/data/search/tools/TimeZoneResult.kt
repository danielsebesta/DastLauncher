package dev.sebesta.dastlauncher.data.search.tools

/**
 * A clock time in another zone. [time] is `HH:mm` in the target zone. [dayOffset] is how many calendar days the
 * target date is ahead of the source date: `+1` when the target is tomorrow, `-1` when it is yesterday, `0` on the
 * same day.
 *
 * @property echo the text that produced this answer, shown above the time the way a calculation echoes its expression.
 */
data class TimeZoneResult(val echo: String, val time: String, val dayOffset: Int)
