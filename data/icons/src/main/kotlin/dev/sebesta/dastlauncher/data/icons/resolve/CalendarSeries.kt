package dev.sebesta.dastlauncher.data.icons.resolve

/** A calendar day is `prefix` plus the day, with no leading zero. */
internal object CalendarSeries {
    fun drawableName(prefix: String, dayOfMonth: Int, drawableNames: Set<String>): String? {
        val name = dayNameOrNull(prefix, dayOfMonth)
        return name?.takeIf { candidate -> candidate in drawableNames }
    }

    private fun dayNameOrNull(prefix: String, dayOfMonth: Int): String? =
        if (dayOfMonth in 1..IconResolver.CALENDAR_DAY_COUNT) dayName(prefix, dayOfMonth) else null

    private fun dayName(prefix: String, dayOfMonth: Int): String = prefix + dayOfMonth
}
