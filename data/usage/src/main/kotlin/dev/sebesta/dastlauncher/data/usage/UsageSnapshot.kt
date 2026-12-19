package dev.sebesta.dastlauncher.data.usage

class UsageSnapshot(private val records: Map<UsageKey, UsageRecord> = emptyMap()) {
    fun level(key: UsageKey, floor: Int = 0): Int {
        val score = records[key]?.score ?: return floor
        return maxOf(UsageLevel.fromScore(score), floor)
    }

    fun lastUsedMillis(key: UsageKey): Long? = records[key]?.lastUsedMillis

    companion object {
        val Empty = UsageSnapshot()
    }
}
