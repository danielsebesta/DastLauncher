package dev.sebesta.dastlauncher.data.usagebreaker

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppEntryId
import kotlinx.coroutines.flow.StateFlow

interface UsageBreakerRepository {
    val flaggedApps: StateFlow<Set<AppEntryId>>

    suspend fun awaitLoaded() = Unit

    suspend fun setFlagged(entry: AppEntry, flagged: Boolean)

    suspend fun replaceFlagged(ids: Set<AppEntryId>) = Unit

    suspend fun toggleFlagged(entry: AppEntry): Boolean {
        val nowFlagged = entry.id !in flaggedApps.value
        setFlagged(entry, nowFlagged)
        return nowFlagged
    }

    fun isFlagged(id: AppEntryId): Boolean = id in flaggedApps.value
}
