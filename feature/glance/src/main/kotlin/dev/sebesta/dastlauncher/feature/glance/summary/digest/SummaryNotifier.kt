package dev.sebesta.dastlauncher.feature.glance.summary.digest

/** Posts the scheduled summary notification. */
internal fun interface SummaryNotifier {
    /** Posts or replaces the one summary notification; a device that blocks notifications posts nothing. */
    fun post(counts: DigestCounts)
}
