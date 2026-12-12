package dev.sebesta.dastlauncher.data.usagebreaker

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppEntryId
import kotlinx.coroutines.flow.StateFlow

/**
 * The apps the user chose to pause before opening (the usage breaker, parity row T5): every launch of a flagged
 * app shows a short pause first.
 *
 * Nothing about a Private Space entry may be stored, so [setFlagged] ignores private entries and
 * [UsageBreakerGate] never pauses one.
 */
interface UsageBreakerRepository {
    /** The flagged entries, as an always-current snapshot the launch path can read synchronously. */
    val flaggedApps: StateFlow<Set<AppEntryId>>

    /** Flags or unflags [entry]. A Private Space entry is ignored: nothing about it is persisted. */
    suspend fun setFlagged(entry: AppEntry, flagged: Boolean)
}
