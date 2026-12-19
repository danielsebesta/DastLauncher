package dev.sebesta.dastlauncher.feature.search.fakes

import dev.sebesta.dastlauncher.data.usage.InMemoryUsageStore
import dev.sebesta.dastlauncher.data.usage.UsageKey
import dev.sebesta.dastlauncher.data.usage.UsageSnapshot
import dev.sebesta.dastlauncher.data.usage.UsageStore

internal class RecordingUsageStore(private val delegate: UsageStore = InMemoryUsageStore()) : UsageStore {
    val opened = mutableListOf<UsageKey>()

    override suspend fun snapshot(): UsageSnapshot = delegate.snapshot()

    override suspend fun recordOpen(key: UsageKey) {
        opened += key
        delegate.recordOpen(key)
    }

    override suspend fun clear() = delegate.clear()
}
