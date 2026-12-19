package dev.sebesta.dastlauncher.feature.glance.summary.digest

import java.time.ZonedDateTime
import javax.inject.Inject

internal fun interface SummaryClock {
    fun now(): ZonedDateTime
}

internal class SystemSummaryClock @Inject constructor() : SummaryClock {
    override fun now(): ZonedDateTime = ZonedDateTime.now()
}
