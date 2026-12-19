package dev.sebesta.dastlauncher.feature.glance.summary.digest

internal interface SummaryAlarms {
    fun setAt(triggerAtMillis: Long)

    fun cancel()
}
