package dev.sebesta.dastlauncher.data.usage

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** A [UsageStore] that lives in memory. Room persistence replaces it later without changing callers. */
class InMemoryUsageStore(
    private val clock: () -> Long = System::currentTimeMillis,
    private val speed: () -> RankingSpeed = { RankingSpeed.Normal },
) : UsageStore {
    private val mutex = Mutex()
    private val records = mutableMapOf<UsageKey, UsageRecord>()

    override suspend fun snapshot(): UsageSnapshot = mutex.withLock {
        val halfLife = speed().halfLifeDays
        if (halfLife == null) {
            records.clear()
            UsageSnapshot.Empty
        } else {
            val now = clock()
            UsageSnapshot(
                records.mapValues { (_, record) -> record.copy(score = UsageDecay.decayed(record, now, halfLife)) },
            )
        }
    }

    override suspend fun recordOpen(key: UsageKey) {
        mutex.withLock {
            val halfLife = speed().halfLifeDays
            if (halfLife == null) {
                records.clear()
            } else if (key.profile != ProfileKind.Private) {
                val now = clock()
                val previous = records[key]?.let { UsageDecay.decayed(it, now, halfLife) } ?: 0.0
                records[key] = UsageRecord(score = previous + 1, lastUsedMillis = now)
            }
        }
    }

    override suspend fun clear() {
        mutex.withLock { records.clear() }
    }
}
