package dev.sebesta.dastlauncher.data.usage

interface UsageStore {
    suspend fun snapshot(): UsageSnapshot

    suspend fun recordOpen(key: UsageKey)

    suspend fun clear()
}
