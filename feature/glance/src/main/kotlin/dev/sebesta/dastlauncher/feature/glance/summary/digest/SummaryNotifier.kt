package dev.sebesta.dastlauncher.feature.glance.summary.digest

internal fun interface SummaryNotifier {
    fun post(counts: DigestCounts)
}
