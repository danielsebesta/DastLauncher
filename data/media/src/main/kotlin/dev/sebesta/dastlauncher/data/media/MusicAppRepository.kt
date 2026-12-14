package dev.sebesta.dastlauncher.data.media

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppEntryId
import kotlinx.coroutines.flow.StateFlow

/**
 * The marked music apps and the suggestion they produce when headphones connect (parity row M3).
 *
 * Nothing about a Private Space entry may be stored, so [setMarked] ignores private entries. The marked packages
 * live in their own DataStore registered with the install-reset registry and carried by the backup catalog.
 */
interface MusicAppRepository {
    /** The packages the user marked as music apps, as an always-current snapshot. */
    val markedPackages: StateFlow<Set<String>>

    /** The latest headphone connection, or null while no headphones are connected. */
    val connection: StateFlow<HeadphoneConnection?>

    /**
     * The suggestion to show now: the first marked package (sorted, so it is stable) for the current connection,
     * or null when nothing is marked, no headphones are connected, or the suggestion for this connection was
     * dismissed. A new connection offers the suggestion again.
     */
    val suggestion: StateFlow<MusicAppSuggestion?>

    /** Marks or unmarks [entry]'s package. A Private Space entry is ignored: nothing about it is persisted. */
    suspend fun setMarked(entry: AppEntry, marked: Boolean)

    /** Flags or unflags [entry] and returns the new state, for a one-tap toggle in a list. */
    suspend fun toggleMarked(entry: AppEntry): Boolean

    /** Synchronous read for list rows that render the current mark. */
    fun isMarked(id: AppEntryId): Boolean

    /** Dismisses the suggestion for the current connection; the next connection may suggest again. */
    fun dismissSuggestion()
}
