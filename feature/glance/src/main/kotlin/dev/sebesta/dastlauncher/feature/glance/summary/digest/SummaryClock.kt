package dev.sebesta.dastlauncher.feature.glance.summary.digest

import java.time.ZonedDateTime
import javax.inject.Inject

/** The wall clock in the zone the device is in right now, so a travelling phone keeps its local summary times. */
internal fun interface SummaryClock {
    fun now(): ZonedDateTime
}

internal class SystemSummaryClock @Inject constructor() : SummaryClock {
    override fun now(): ZonedDateTime = ZonedDateTime.now()
}
