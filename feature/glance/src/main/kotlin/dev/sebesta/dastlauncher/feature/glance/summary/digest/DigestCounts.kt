package dev.sebesta.dastlauncher.feature.glance.summary.digest

/** The only things the summary notification says: how many notifications are waiting, and from how many apps. */
internal data class DigestCounts(val notifications: Int, val apps: Int)
