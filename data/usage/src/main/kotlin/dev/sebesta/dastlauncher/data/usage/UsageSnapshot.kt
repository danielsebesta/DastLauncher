package dev.sebesta.dastlauncher.data.usage

class UsageSnapshot(private val records: Map<UsageKey, UsageRecord> = emptyMap()) {
    fun level(key: UsageKey): Int = UsageLevel.fromScore(score(key))

    fun score(key: UsageKey): Double = records[key]?.score ?: 0.0

    fun lastUsedMillis(key: UsageKey): Long? = records[key]?.lastUsedMillis

    companion object {
        val Empty = UsageSnapshot()
    }
}
