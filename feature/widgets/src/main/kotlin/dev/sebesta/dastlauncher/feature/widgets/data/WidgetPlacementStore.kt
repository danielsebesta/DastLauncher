package dev.sebesta.dastlauncher.feature.widgets.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

/** Saves placements: provider, profile, size and the device-local widget id. Never widget content. */
@Suppress("TooManyFunctions")
interface WidgetPlacementStore {
    /** The committed widget under the header, or null. A pending placement is never emitted. */
    fun observeHomeInline(): Flow<WidgetPlacement?>

    /** All committed home inline widgets in display order. Pending placements are never emitted. */
    fun observeHomeInlineList(): Flow<List<WidgetPlacement>> = observeHomeInline().map { listOfNotNull(it) }

    /** Every committed widget placed inside a popup (parity W7 and W8); pending placements are never emitted. */
    fun observePopupWidgets(): Flow<List<WidgetPlacement>> = flowOf(emptyList())

    suspend fun list(): List<WidgetPlacement>

    suspend fun get(uuid: String): WidgetPlacement?

    suspend fun save(placement: WidgetPlacement)

    /**
     * Ends the pending state of [uuid] and removes any other committed placement on its surface, in one transaction.
     * Null when [uuid] is unknown or already committed.
     */
    suspend fun commit(uuid: String): WidgetCommit?

    /**
     * Ends the pending state of [uuid] while keeping existing placements on its surface. When [replaceTargetUuid] is
     * non-null, only that placement is removed and its position in the order is reused; when null, [uuid] is
     * appended at the end. Null when [uuid] is unknown or already committed.
     */
    suspend fun commitIncremental(uuid: String, replaceTargetUuid: String?): WidgetCommit? = commit(uuid)

    /** Persists a resized height for an existing placement; the caller clamps it to the provider's bounds first. */
    suspend fun resize(uuid: String, heightDp: Int)

    /** Persists whether an existing placement spans full screen width without side padding. */
    suspend fun setFullWidth(uuid: String, fullWidth: Boolean) = Unit

    /**
     * Persists whether [uuid] covers the screen. Turning it on clears the flag on every other placement, so only one
     * widget fills the screen.
     */
    suspend fun setFillsScreen(uuid: String, fillsScreen: Boolean) = Unit

    /**
     * Persists whether [uuid] stands in for the glance clock. Turning it on clears the flag on every other
     * placement, so only one widget replaces the clock.
     */
    suspend fun setReplacesClock(uuid: String, replacesClock: Boolean) = Unit

    /** Moves an existing committed placement by [delta] positions (-1 for up, +1 for down) within its surface. */
    suspend fun moveOrder(uuid: String, delta: Int) = Unit

    /** Committed stacks on every surface, assembled from placement membership. */
    fun observeStacks(): Flow<List<WidgetStackRecord>> = flowOf(emptyList())

    suspend fun stacks(): List<WidgetStackRecord> = emptyList()

    /**
     * Adds the committed placement [uuid] to a stack on its surface: an existing stack with room when one
     * exists, otherwise a new stack paired with the nearest eligible placement. False when there is nothing
     * to stack with or the stack limit is reached.
     */
    suspend fun addToStack(uuid: String): Boolean = false

    /** Takes [uuid] out of its stack. The stack dissolves when fewer than two pages remain. */
    suspend fun removeFromStack(uuid: String): Boolean = false

    /** Remembers the page a stack is showing so a recreated host opens on it. */
    suspend fun selectStackPage(stackId: String, page: Int) = Unit

    /**
     * Forms a stack over [memberUuids] in page order, opening on [activeIndex], with the members sharing one outer
     * position. A restore meets placements that came from a file and no stack rows at all, so it builds the stack
     * here instead of pairing widgets the way [addToStack] does. Ids that are unknown, pending, full screen, replace
     * the clock, sit in a popup or lie on another surface than the first accepted one are ignored, and at most four
     * survivors are stacked. The id of the new stack, or null when fewer than two placements qualify.
     */
    suspend fun createStack(memberUuids: List<String>, activeIndex: Int = 0): String? = null

    suspend fun delete(uuid: String)
}
