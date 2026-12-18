package dev.sebesta.dastlauncher.feature.home

import dev.sebesta.dastlauncher.core.model.ActiveMode
import dev.sebesta.dastlauncher.core.model.PendingUndoAction
import dev.sebesta.dastlauncher.core.model.UndoAnnouncementKind
import dev.sebesta.dastlauncher.core.model.UndoOfferResult
import dev.sebesta.dastlauncher.core.model.UndoRefusal
import dev.sebesta.dastlauncher.core.model.UndoResult
import dev.sebesta.dastlauncher.core.model.UndoTracker

/*
 * Home's side of undo (queue points 71-72): the pure model is UndoTracker (PR #453) on the modes
 * model (PR #449); this coordinator is the one place the view model talks to, so the snackbar, the
 * mode switch and the store writes cannot disagree about what is still undoable.
 *
 * The action itself is applied and persisted by the caller before offer(), exactly as today; undo
 * writes the inverse through [UndoRestorePort.restore]. Expiry, dismissal, replacement and a mode
 * change all commit: the snapshot is dropped, the action stands, and [UndoRestorePort.committed]
 * runs once for bookkeeping (re-reporting the pinned-shortcut set). A mode change commits because
 * applying a mode rewrites favourites and hidden levels, so a snapshot taken before it would
 * restore positions into a list that no longer means the same thing.
 *
 * A refused offer (Private Space, invalid snapshot, undo disabled) stores nothing and leaves any
 * earlier pending undo untouched; the caller keeps today's confirmation flow for that action and
 * shows no undo snackbar. Private entries therefore never reach a snapshot, a label or a log line:
 * [label] is only ever held for an accepted offer, which cannot name one.
 *
 * Main-thread confined, like the tracker. No Android imports: the view model passes
 * SystemClock.elapsedRealtime as [clockMs], a monotonic clock, never wall time.
 */

/** Writes the inverse of an action, and the bookkeeping for an action that stands. */
interface UndoRestorePort {
    /** Restores the exact prior state from [action]'s snapshot. False when any part could not be put back. */
    suspend fun restore(action: PendingUndoAction): Boolean

    /** [action] stands for good (expired, dismissed, replaced, mode changed). Runs exactly once per offer. */
    suspend fun committed(action: PendingUndoAction) = Unit
}

/** What the view model should show after offering an action for undo. */
sealed interface UndoOfferOutcome {
    /**
     * Show the snackbar: announce [announcementKind] for [label] as a live region, offer Undo for
     * [remainingMs]. Any previous pending undo has already committed.
     */
    data class Offered(
        val announcementKind: UndoAnnouncementKind,
        val label: String,
        val remainingMs: Long,
    ) : UndoOfferOutcome

    /** Show no undo snackbar; keep the confirmation flow. Any earlier pending undo is untouched. */
    data class Refused(val reason: UndoRefusal) : UndoOfferOutcome
}

/** What happened when Undo was tapped. */
sealed interface UndoTapOutcome {
    /** Restored; announce [announcementKind] for [label]. */
    data class Restored(val announcementKind: UndoAnnouncementKind, val label: String) : UndoTapOutcome

    /** The inverse write failed; the action stands. Say so, do not announce a restore. */
    data class RestoreFailed(val announcementKind: UndoAnnouncementKind, val label: String) : UndoTapOutcome

    /** The window had passed; the action committed instead of restoring. */
    data object Expired : UndoTapOutcome

    /** Nothing was pending (double tap, or the snackbar outlived its snapshot). */
    data object NothingPending : UndoTapOutcome
}

class UndoCoordinator(
    private val port: UndoRestorePort,
    private val clockMs: () -> Long,
    private val tracker: UndoTracker = UndoTracker(),
) {
    private var pendingLabel: String? = null
    private var lastMode: ActiveMode? = null
    private var modeSeen = false

    /** The label of the pending undo, for rebuilding the snackbar after a configuration change. */
    val label: String? get() = pendingLabel

    /** Milliseconds of undo left, 0 when nothing is undoable. For the snackbar's duration. */
    fun remainingMs(): Long = tracker.pendingAt(clockMs())?.remainingMs(clockMs()) ?: 0

    /**
     * Holds [action] as the one pending undo. Call after the action's own write has succeeded;
     * [label] names the app or folder in the announcement and is held only if the offer is accepted.
     */
    suspend fun offer(action: PendingUndoAction, label: String): UndoOfferOutcome =
        when (val result = tracker.offer(action, clockMs())) {
            is UndoOfferResult.Accepted -> {
                result.committedPrevious?.let { port.committed(it) }
                pendingLabel = label
                UndoOfferOutcome.Offered(
                    announcementKind = action.announcementKind,
                    label = label,
                    remainingMs = result.pending.remainingMs(clockMs()),
                )
            }

            is UndoOfferResult.Refused -> UndoOfferOutcome.Refused(result.reason)
        }

    /** Undo tapped. Consumes the pending action either way; a late tap commits instead of restoring. */
    suspend fun undo(): UndoTapOutcome {
        val label = pendingLabel.orEmpty()
        return when (val result = tracker.undo(clockMs())) {
            is UndoResult.Restored -> {
                pendingLabel = null
                if (port.restore(result.action)) {
                    UndoTapOutcome.Restored(result.action.restoredAnnouncementKind, label)
                } else {
                    UndoTapOutcome.RestoreFailed(result.action.restoredAnnouncementKind, label)
                }
            }

            is UndoResult.Expired -> {
                pendingLabel = null
                port.committed(result.committed)
                UndoTapOutcome.Expired
            }

            UndoResult.NothingPending -> UndoTapOutcome.NothingPending
        }
    }

    /** The snackbar timed out. Commits once the window has passed; a no-op while undo is still offered. */
    suspend fun expire() {
        tracker.expire(clockMs())?.let { committed ->
            pendingLabel = null
            port.committed(committed)
        }
    }

    /** The snackbar was swiped away or another surface took over: commit now, whatever window is left. */
    suspend fun dismiss() {
        tracker.dismiss()?.let { committed ->
            pendingLabel = null
            port.committed(committed)
        }
    }

    /**
     * The active mode changed (manual, NFC or schedule): commit any pending undo, because applying
     * the mode rewrites the favourites and hidden levels the snapshot's positions refer to. The
     * first call only records the mode home started in. Call before applying the new mode.
     */
    suspend fun onModeChanged(active: ActiveMode) {
        val previous = lastMode
        lastMode = active
        if (!modeSeen) {
            modeSeen = true
            return
        }
        if (previous?.mode?.id != active.mode?.id || previous?.activation != active.activation) {
            dismiss()
        }
    }
}
