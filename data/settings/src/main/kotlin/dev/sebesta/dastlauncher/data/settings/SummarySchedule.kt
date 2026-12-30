package dev.sebesta.dastlauncher.data.settings

data class SummarySchedule(
    val enabled: Boolean = false,
    val times: List<SummaryTime> = DEFAULT_TIMES,
    val collectQuiet: Boolean = false,
) {
    val canAddTime: Boolean get() = times.size < MAX_TIMES

    fun withTime(time: SummaryTime): SummarySchedule = copy(times = normalizedTimes(times + time))

    fun withoutTime(time: SummaryTime): SummarySchedule =
        if (times.size <= 1) this else copy(times = normalizedTimes(times - time))

    fun withTimeReplaced(old: SummaryTime, new: SummaryTime): SummarySchedule =
        copy(times = normalizedTimes(times.map { if (it == old) new else it }))

    fun normalized(): SummarySchedule = copy(times = normalizedTimes(times))

    companion object {
        const val MAX_TIMES: Int = 4

        val DEFAULT_TIMES: List<SummaryTime> = listOf(SummaryTime(8, 0), SummaryTime(13, 0), SummaryTime(19, 0))

        fun fromStored(enabled: Boolean?, times: List<String>?): SummarySchedule =
            SummarySchedule(
                enabled = enabled ?: false,
                times = normalizedTimes(times.orEmpty().mapNotNull(SummaryTime::parse)),
            )

        private fun normalizedTimes(times: List<SummaryTime>): List<SummaryTime> =
            times.distinct().sorted().take(MAX_TIMES).ifEmpty { DEFAULT_TIMES }
    }
}
