package dev.sebesta.dastlauncher.data.usage

/** What is stored for an item: a score as it stood at [lastUsedMillis], never the text that found the item. */
data class UsageRecord(
    val score: Double,
    val lastUsedMillis: Long,
)
