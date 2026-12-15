package dev.sebesta.dastlauncher.feature.glance.summary.digest

/**
 * The one alarm that fires the scheduled summary: arming it again replaces the earlier one, so there is never more
 * than one pending.
 */
internal interface SummaryAlarms {
    /** Fires once at [triggerAtMillis] or soon after, also while the device idles; never at an exact time. */
    fun setAt(triggerAtMillis: Long)

    fun cancel()
}
