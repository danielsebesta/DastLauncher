package dev.sebesta.dastlauncher.data.usage

/** Scores of all items, already decayed to one moment, so that ranking one run sees consistent levels. */
class UsageSnapshot(private val records: Map<UsageKey, UsageRecord> = emptyMap()) {
    fun level(key: UsageKey, floor: Int = 0): Int {
        val score = records[key]?.score ?: return floor
        return maxOf(UsageLevel.fromScore(score), floor)
    }

    /** When the item was last opened, or null when no use is recorded. */
    fun lastUsedMillis(key: UsageKey): Long? = records[key]?.lastUsedMillis

    companion object {
        val Empty = UsageSnapshot()
    }
}
