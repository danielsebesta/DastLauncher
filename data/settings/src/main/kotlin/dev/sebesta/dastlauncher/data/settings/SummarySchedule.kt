package dev.sebesta.dastlauncher.data.settings

/**
 * When the launcher posts its scheduled "Notification summary" notification (notifications spec §2.9): off by
 * default, and then at up to [MAX_TIMES] daily times. [times] is never empty, sorted and free of duplicates, so a
 * schedule that is switched on always has a time to fire at.
 */
data class SummarySchedule(
    val enabled: Boolean = false,
    val times: List<SummaryTime> = DEFAULT_TIMES,
) {
    val canAddTime: Boolean get() = times.size < MAX_TIMES

    /** This schedule with [time] added; a duplicate or a fifth time changes nothing. */
    fun withTime(time: SummaryTime): SummarySchedule = copy(times = normalizedTimes(times + time))

    /** This schedule without [time]; the last time cannot be removed, because a schedule needs one. */
    fun withoutTime(time: SummaryTime): SummarySchedule =
        if (times.size <= 1) this else copy(times = normalizedTimes(times - time))

    /** This schedule with the time [old] moved to [new]; moving onto another time merges the two. */
    fun withTimeReplaced(old: SummaryTime, new: SummaryTime): SummarySchedule =
        copy(times = normalizedTimes(times.map { if (it == old) new else it }))

    /** This schedule in canonical form, whatever list it was built with. */
    fun normalized(): SummarySchedule = copy(times = normalizedTimes(times))

    companion object {
        const val MAX_TIMES: Int = 4

        val DEFAULT_TIMES: List<SummaryTime> = listOf(SummaryTime(8, 0), SummaryTime(13, 0), SummaryTime(19, 0))

        /**
         * Builds a schedule from stored or backed-up text. A time that does not read is dropped, and a list with no
         * readable time falls back to the defaults, so a damaged value never breaks the schedule around it.
         */
        fun fromStored(enabled: Boolean?, times: List<String>?): SummarySchedule =
            SummarySchedule(
                enabled = enabled ?: false,
                times = normalizedTimes(times.orEmpty().mapNotNull(SummaryTime::parse)),
            )

        private fun normalizedTimes(times: List<SummaryTime>): List<SummaryTime> =
            times.distinct().sorted().take(MAX_TIMES).ifEmpty { DEFAULT_TIMES }
    }
}
