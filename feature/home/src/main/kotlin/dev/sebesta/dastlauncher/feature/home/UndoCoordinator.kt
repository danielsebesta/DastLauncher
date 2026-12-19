package dev.sebesta.dastlauncher.feature.home

import dev.sebesta.dastlauncher.core.model.ActiveMode
import dev.sebesta.dastlauncher.core.model.PendingUndoAction
import dev.sebesta.dastlauncher.core.model.UndoAnnouncementKind
import dev.sebesta.dastlauncher.core.model.UndoOfferResult
import dev.sebesta.dastlauncher.core.model.UndoRefusal
import dev.sebesta.dastlauncher.core.model.UndoResult
import dev.sebesta.dastlauncher.core.model.UndoTracker
import dev.sebesta.dastlauncher.core.model.undoRefusalOrNull
import dev.sebesta.dastlauncher.data.library.ShortcutKey
import dev.sebesta.dastlauncher.data.library.ShortcutSnapshot
import dev.sebesta.dastlauncher.data.library.ProfileKind as StoredProfileKind

/*
 * Home's side of undo (queue points 71-72/82): the pure model is UndoTracker
 * (PR #453) on the modes model (PR #449), the snackbar timing is
 * UndoSnackbarPolicy (PR #466); this coordinator is the one place the view
 * model talks to, so the snackbar, the mode switch and the store writes
 * cannot disagree about what is still undoable.
 *
 * One slot for every undo home offers. The model actions (folder deleted,
 * app hidden, favourite removed) and the listed-shortcut removal snapshot
 * (`ShortcutSnapshot`, PR #461) are two shapes in the same slot: offering
 * either commits whichever was pending, exactly once, so two snapshots can
 * never restore positions into a list the other one changed. There is no
 * second pending field in the view model and no path that just drops a
 * snapshot: snackbar timeout and swipe, a plain message replacing the
 * snackbar, a mode change, a profile lock, losing the home role and home
 * stopping all funnel into expire() or dismiss().
 *
 * The action itself is applied and persisted by the caller before offer(),
 * exactly as today; undo writes the inverse through the ports. Expiry,
 * dismissal, replacement and a mode change all commit: the snapshot is
 * dropped, the action stands, and the port's committed() runs once for
 * bookkeeping (for a shortcut, re-reporting the pinned set, rule 51).
 *
 * The plan is read per offer — TalkBack can start mid-session — and stored
 * beside the label, so a snackbar rebuilt after rotation reuses the same
 * dismissal mode with remainingMs(), never a fresh window.
 *
 * A refused offer (Private Space, invalid snapshot, undo disabled) stores
 * nothing and leaves any earlier pending undo untouched, label and plan
 * included; the caller keeps today's confirmation flow for that action and
 * shows no undo snackbar. Private entries therefore never reach a snapshot,
 * a label or a log line: [label] is only ever held for an accepted offer,
 * which cannot name one, and [HomePendingUndo.Shortcut] redacts its
 * toString because the snapshot it wraps does not.
 *
 * Main-thread confined, like the tracker. No Android imports: the view model
 * passes SystemClock.elapsedRealtime as [clockMs], a monotonic clock, never
 * wall time, and reads the accessibility facts behind [UndoSnackbarPolicy]
 * at offer time.
 */

/** Writes the inverse of a model action, and the bookkeeping for an action that stands. */
interface UndoRestorePort {
    /** Restores the exact prior state from [action]'s snapshot. False when any part could not be put back. */
    suspend fun restore(action: PendingUndoAction): Boolean

    /** [action] stands for good (expired, dismissed, replaced, mode changed). Runs exactly once per offer. */
    suspend fun committed(action: PendingUndoAction) = Unit
}

/**
 * The shortcut half of the slot, over the restore path PR #461 already has.
 * Both directions re-report the complete pinned set of the shortcut's
 * package and profile (rule 51): restoring changes it back, committing
 * confirms the removal in it. The adapter owns that report, because only it
 * knows the profiles; this coordinator only guarantees each runs once.
 */
interface ShortcutUndoPort {
    /** Puts [snapshot] back and re-reports the pinned set. False when it could not be put back. */
    suspend fun restore(key: ShortcutKey, snapshot: ShortcutSnapshot): Boolean

    /** The removal stands for good; re-report the pinned set. Runs exactly once per offer. */
    suspend fun committed(key: ShortcutKey, snapshot: ShortcutSnapshot) = Unit
}

/** Which list a removed shortcut left, so the snackbar keeps its exact wording. */
sealed interface ShortcutRemovalKind {
    /** Left favourites; [listed] says it stays in the alphabetical list. */
    data class FromFavourites(val listed: Boolean) : ShortcutRemovalKind

    /** A listed shortcut was removed completely: list, favourites, folders, label. */
    data object FromList : ShortcutRemovalKind

    /** Left one folder, and nothing else. */
    data object FromFolder : ShortcutRemovalKind
}

/**
 * What the one slot holds. [Model] is a [PendingUndoAction]; [Shortcut]
 * keeps PR #461's richer snapshot as it is — custom label and an emptied
 * folder's name and row are the two things the model shape cannot carry —
 * rather than re-modelling it and losing them.
 */
sealed interface HomePendingUndo {
    data class Model(val action: PendingUndoAction) : HomePendingUndo {
        override fun toString(): String = "HomePendingUndo.Model(action=$action)"
    }

    data class Shortcut(
        val key: ShortcutKey,
        val snapshot: ShortcutSnapshot,
        val removal: ShortcutRemovalKind,
    ) : HomePendingUndo {
        // The snapshot's own toString prints the package, shortcut id, custom
        // label and folder names; none of that may reach a log line.
        override fun toString(): String =
            "HomePendingUndo.Shortcut(profile=${key.profile}, removal=$removal, folders=${snapshot.folders.size})"
    }
}

/** Which shape is pending, for rebuilding the snackbar without touching the snapshot. */
enum class HomePendingUndoKind {
    Model,
    Shortcut,
}

/** What the view model should show after offering an action for undo. */
sealed interface UndoOfferOutcome {
    /**
     * Show the snackbar: announce [announcementKind] for [label] as a live
     * region, offer Undo for [remainingMs], dismissing as [plan] says.
     * [shortcutRemoval] is set only for a shortcut removal, whose wording
     * depends on which list it left. Any previous pending undo, of either
     * shape, has already committed.
     */
    data class Offered(
        val announcementKind: UndoAnnouncementKind,
        val label: String,
        val plan: UndoSnackbarPlan,
        val remainingMs: Long,
        val shortcutRemoval: ShortcutRemovalKind? = null,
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
    private val shortcutPort: ShortcutUndoPort,
    private val clockMs: () -> Long,
    private val tracker: UndoTracker<HomePendingUndo> = UndoTracker(refusal = ::homePendingUndoRefusal),
) {
    private var pendingLabel: String? = null
    private var pendingPlan: UndoSnackbarPlan? = null
    private var lastModeId: String? = null
    private var modeSeen = false

    /** The label of the pending undo, for rebuilding the snackbar after a configuration change. */
    val label: String? get() = pendingLabel

    /** The plan the pending undo was offered under; a rebuild reuses it, never re-reads accessibility. */
    val plan: UndoSnackbarPlan? get() = pendingPlan

    /** Which shape is still undoable, or null when nothing is (including an expired, uncommitted slot). */
    val pendingKind: HomePendingUndoKind?
        get() = when (tracker.pendingAt(clockMs())?.action) {
            is HomePendingUndo.Model -> HomePendingUndoKind.Model
            is HomePendingUndo.Shortcut -> HomePendingUndoKind.Shortcut
            null -> null
        }

    /** Milliseconds of undo left, 0 when nothing is undoable. For the snackbar's duration. */
    fun remainingMs(): Long {
        val now = clockMs()
        return tracker.pendingAt(now)?.remainingMs(now) ?: 0
    }

    /**
     * Holds [action] as the one pending undo under [plan]. Call after the
     * action's own write has succeeded; [label] names the app or folder in
     * the announcement and is held only if the offer is accepted.
     */
    suspend fun offer(action: PendingUndoAction, label: String, plan: UndoSnackbarPlan): UndoOfferOutcome =
        offer(HomePendingUndo.Model(action), label, plan)

    /**
     * Holds a shortcut removal as the one pending undo under [plan], with
     * the same window, replacement and refusal rules as a model action.
     * [snapshot] is the one taken before the removal; a removal that could
     * not be snapshotted offers nothing and keeps its plain message.
     */
    suspend fun offerShortcut(
        key: ShortcutKey,
        snapshot: ShortcutSnapshot,
        removal: ShortcutRemovalKind,
        label: String,
        plan: UndoSnackbarPlan,
    ): UndoOfferOutcome = offer(HomePendingUndo.Shortcut(key, snapshot, removal), label, plan)

    private suspend fun offer(pending: HomePendingUndo, label: String, plan: UndoSnackbarPlan): UndoOfferOutcome =
        when (val result = tracker.offer(pending, clockMs(), windowMs = plan.windowMs)) {
            is UndoOfferResult.Accepted -> {
                // Install the new pending whole before committing the old
                // one, so a failing bookkeeping write cannot leave the slot
                // naming the action it just replaced.
                pendingLabel = label
                pendingPlan = plan
                result.committedPrevious?.let { commit(it) }
                UndoOfferOutcome.Offered(
                    announcementKind = pending.announcementKind,
                    label = label,
                    plan = plan,
                    remainingMs = result.pending.remainingMs(clockMs()),
                    shortcutRemoval = (pending as? HomePendingUndo.Shortcut)?.removal,
                )
            }

            is UndoOfferResult.Refused -> UndoOfferOutcome.Refused(result.reason)
        }

    /** Undo tapped. Consumes the pending action either way; a late tap commits instead of restoring. */
    suspend fun undo(): UndoTapOutcome {
        val label = pendingLabel.orEmpty()
        return when (val result = tracker.undo(clockMs())) {
            is UndoResult.Restored -> {
                clearPending()
                if (restore(result.action)) {
                    UndoTapOutcome.Restored(result.action.restoredAnnouncementKind, label)
                } else {
                    UndoTapOutcome.RestoreFailed(result.action.restoredAnnouncementKind, label)
                }
            }

            is UndoResult.Expired -> {
                clearPending()
                commit(result.committed)
                UndoTapOutcome.Expired
            }

            UndoResult.NothingPending -> UndoTapOutcome.NothingPending
        }
    }

    /** The snackbar timed out. Commits once the window has passed; a no-op while undo is still offered. */
    suspend fun expire() {
        tracker.expire(clockMs())?.let { committed ->
            clearPending()
            commit(committed)
        }
    }

    /**
     * Commit now, whatever window is left: the snackbar was swiped away, a
     * plain message replaced it, the profile locked, the home role was lost
     * or home stopped. Every one of those paths comes through here, so the
     * snapshot is never simply dropped.
     */
    suspend fun dismiss() {
        tracker.dismiss()?.let { committed ->
            clearPending()
            commit(committed)
        }
    }

    /**
     * The active mode changed (manual, NFC or schedule): commit any pending
     * undo, because applying a mode changes the favourites and hidden levels
     * the snapshot's positions refer to. Only a change of mode id commits —
     * the same mode becoming active a different way (manual, then schedule)
     * moves no row, so it must not eat a pending undo. The first call only
     * records the mode home started in. Call before applying the new mode.
     */
    suspend fun onModeChanged(active: ActiveMode) {
        val previousId = lastModeId
        lastModeId = active.mode?.id
        if (!modeSeen) {
            modeSeen = true
            return
        }
        if (previousId != active.mode?.id) {
            dismiss()
        }
    }

    private fun clearPending() {
        pendingLabel = null
        pendingPlan = null
    }

    private suspend fun restore(pending: HomePendingUndo): Boolean = when (pending) {
        is HomePendingUndo.Model -> port.restore(pending.action)
        is HomePendingUndo.Shortcut -> shortcutPort.restore(pending.key, pending.snapshot)
    }

    private suspend fun commit(pending: HomePendingUndo) {
        when (pending) {
            is HomePendingUndo.Model -> port.committed(pending.action)
            is HomePendingUndo.Shortcut -> shortcutPort.committed(pending.key, pending.snapshot)
        }
    }

    private val HomePendingUndo.announcementKind: UndoAnnouncementKind
        get() = when (this) {
            is HomePendingUndo.Model -> action.announcementKind
            is HomePendingUndo.Shortcut -> UndoAnnouncementKind.ShortcutRemoved
        }

    private val HomePendingUndo.restoredAnnouncementKind: UndoAnnouncementKind
        get() = when (this) {
            is HomePendingUndo.Model -> action.restoredAnnouncementKind
            is HomePendingUndo.Shortcut -> UndoAnnouncementKind.ShortcutRestored
        }
}

/**
 * Why a pending undo may not be held, or null when it may. The model half is
 * the model's own rule; the shortcut half mirrors it fail-closed: a Private
 * Space shortcut is refused whole, and a snapshot that does not name the key
 * it was offered under, or whose positions cannot restore exactly, is not
 * held. The removal origin is announcement routing, not restore data, so it
 * is not cross-checked against the snapshot.
 */
internal fun homePendingUndoRefusal(pending: HomePendingUndo): UndoRefusal? = when (pending) {
    is HomePendingUndo.Model -> pending.action.undoRefusalOrNull()
    is HomePendingUndo.Shortcut -> pending.shortcutRefusalOrNull()
}

private fun HomePendingUndo.Shortcut.shortcutRefusalOrNull(): UndoRefusal? = when {
    key.profile == StoredProfileKind.Private -> UndoRefusal.PrivateEntry

    snapshot.key != key -> UndoRefusal.InvalidSnapshot

    key.packageName.isBlank() || key.shortcutId.isBlank() -> UndoRefusal.InvalidSnapshot

    (snapshot.favouriteIndex ?: 0) < 0 -> UndoRefusal.InvalidSnapshot

    snapshot.folders.size > UndoTracker.MAX_FOLDER_MEMBERS -> UndoRefusal.InvalidSnapshot

    snapshot.folders.any {
        it.folderId <= 0 || it.memberIndex < 0 || (it.folderFavouriteIndex ?: 0) < 0
    } -> UndoRefusal.InvalidSnapshot

    snapshot.folders.distinctBy { it.folderId }.size != snapshot.folders.size -> UndoRefusal.InvalidSnapshot

    else -> null
}
