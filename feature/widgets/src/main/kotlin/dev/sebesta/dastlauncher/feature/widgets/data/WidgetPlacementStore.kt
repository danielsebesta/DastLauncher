package dev.sebesta.dastlauncher.feature.widgets.data

import kotlinx.coroutines.flow.Flow

/** Saves placements: provider, profile, size and the device-local widget id. Never widget content. */
interface WidgetPlacementStore {
    /** The committed widget under the header, or null. A pending placement is never emitted. */
    fun observeHomeInline(): Flow<WidgetPlacement?>

    suspend fun list(): List<WidgetPlacement>

    suspend fun get(uuid: String): WidgetPlacement?

    suspend fun save(placement: WidgetPlacement)

    /**
     * Ends the pending state of [uuid] and removes any other committed placement on its surface, in one transaction.
     * Null when [uuid] is unknown or already committed.
     */
    suspend fun commit(uuid: String): WidgetCommit?

    suspend fun delete(uuid: String)
}
