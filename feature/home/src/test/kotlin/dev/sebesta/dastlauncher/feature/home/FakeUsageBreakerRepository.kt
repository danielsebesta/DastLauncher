package dev.sebesta.dastlauncher.feature.home

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.data.usagebreaker.UsageBreakerRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/** Keeps the flagged apps in memory. */
internal class FakeUsageBreakerRepository : UsageBreakerRepository {
    val flagged = MutableStateFlow<Set<AppEntryId>>(emptySet())
    override val flaggedApps: StateFlow<Set<AppEntryId>> = flagged

    override suspend fun setFlagged(entry: AppEntry, flagged: Boolean) {
        this.flagged.value = if (flagged) this.flagged.value + entry.id else this.flagged.value - entry.id
    }
}
