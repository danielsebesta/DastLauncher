package dev.sebesta.dastlauncher.core.model

/*
 * The single pending undo (queue item 11): at most one action can be taken
 * back at a time, for one short window, matching the one snackbar home
 * already shows. Pure logic with the clock passed in, like
 * [ReturnPositionTracker]: times are monotonic milliseconds
 * (`SystemClock.elapsedRealtime`), never wall time, and expiry is evaluated
 * when the caller asks, so nothing polls or wakes the device. The caller
 * schedules one dismissal at the end of the window — the snackbar's own
 * timeout — and calls [UndoTracker.expire] or [UndoTracker.dismiss] then.
 *
 * The tracker is generic over what it holds because home has two snapshot
 * shapes and still only one slot: the model actions in [PendingUndoAction],
 * and the listed-shortcut snapshot, which lives in `:data:library` and so
 * cannot be named from here. One generic slot means replacement, deadline
 * and expiry semantics exist exactly once, whichever shape is pending; the
 * caller supplies the refusal rule for its shape ([UndoTracker] constructor)
 * and, for the model actions, that rule is [undoRefusalOrNull]. The held
 * type's `toString` must be redacted to a kind and counts, as every
 * [PendingUndoAction] is: [PendingUndo] prints it.
 *
 * The window is per offer, not fixed at construction: whether an
 * accessibility service is running is read when the offer is made, because
 * TalkBack can start mid-session, and rebuilding the tracker per offer
 * would lose the pending slot. [UndoTracker.windowMs] is only the default
 * an offer without its own window falls back to.
 *
 * Commit means the snapshot is dropped and the already-applied action
 * stands; the committed action is handed back so the caller can finish any
 * bookkeeping (for example re-reporting pinned shortcuts) exactly once.
 * Replacement commits the previous action the same way. A refused offer
 * changes nothing: an earlier pending undo stays undoable.
 *
 * Not thread-safe: confine it to one thread, as a ViewModel would.
 */

/** One action inside its undo window, offered at [offeredAtElapsedMs] on a monotonic clock. */
data class PendingUndo<T>(
    val action: T,
    val offeredAtElapsedMs: Long,
    val windowMs: Long,
) {
    /** When the window ends, saturated so a clock near the end of time cannot wrap it into the past. */
    val expiresAtElapsedMs: Long
        get() = if (offeredAtElapsedMs > Long.MAX_VALUE - windowMs) {
            Long.MAX_VALUE
        } else {
            offeredAtElapsedMs + windowMs
        }

    /** Whether undo is still offered at [nowElapsedMs]. The last millisecond of the window still counts. */
    fun isUndoableAt(nowElapsedMs: Long): Boolean = nowElapsedMs - offeredAtElapsedMs in 0..windowMs

    /** Milliseconds of undo left at [nowElapsedMs], 0 once the window has passed. For the snackbar's timing. */
    fun remainingMs(nowElapsedMs: Long): Long =
        (windowMs - (nowElapsedMs - offeredAtElapsedMs)).coerceIn(0, windowMs)

    override fun toString(): String = "PendingUndo(action=$action, windowMs=$windowMs)"
}

/** The outcome of offering an action for undo. */
sealed interface UndoOfferResult<out T> {
    /**
     * The action is now the pending undo. [committedPrevious] is the action it
     * replaced, already committed, or null when there was none.
     */
    data class Accepted<T>(
        val pending: PendingUndo<T>,
        val committedPrevious: T?,
    ) : UndoOfferResult<T>

    /** Nothing was stored and any earlier pending undo is untouched. Keep the confirmation flow for this action. */
    data class Refused(val reason: UndoRefusal) : UndoOfferResult<Nothing>
}

/** The outcome of asking to undo. */
sealed interface UndoResult<out T> {
    /** Undo in time: write the inverse of [action] from its snapshot. */
    data class Restored<T>(val action: T) : UndoResult<T>

    /** The window had already passed: [committed] stands, exactly as if it had expired unnoticed. */
    data class Expired<T>(val committed: T) : UndoResult<T>

    /** There was nothing to undo. */
    data object NothingPending : UndoResult<Nothing>
}

/**
 * Holds the one pending undo of shape [T]. [refusal] is the fail-closed rule
 * for that shape — Private Space, an inexact snapshot — checked on every
 * offer before anything is stored or replaced; the default refuses nothing,
 * which is only right for a shape that cannot name a private entry.
 */
class UndoTracker<T>(
    private val windowMs: Long = DEFAULT_WINDOW_MS,
    private val refusal: (T) -> UndoRefusal? = { null },
) {
    init {
        require(windowMs in 0..MAX_WINDOW_MS) { "windowMs out of range" }
    }

    private var pending: PendingUndo<T>? = null

    /**
     * Holds [action] as the one pending undo from [nowElapsedMs] for
     * [windowMs] — the window decided for this offer, for example extended
     * because an accessibility service is running right now — committing
     * whatever was pending before. Refuses, storing nothing and leaving any
     * earlier pending undo untouched, when the window is zero, when the
     * snapshot names a Private Space entry, or when it could not restore
     * exactly. An out-of-range [windowMs] is a programming error and throws
     * before anything is stored or replaced.
     */
    fun offer(
        action: T,
        nowElapsedMs: Long,
        windowMs: Long = this.windowMs,
    ): UndoOfferResult<T> {
        require(windowMs in 0..MAX_WINDOW_MS) { "windowMs out of range" }
        if (windowMs == 0L) return UndoOfferResult.Refused(UndoRefusal.Disabled)
        refusal(action)?.let { return UndoOfferResult.Refused(it) }
        val committedPrevious = pending?.action
        val accepted = PendingUndo(action = action, offeredAtElapsedMs = nowElapsedMs, windowMs = windowMs)
        pending = accepted
        return UndoOfferResult.Accepted(pending = accepted, committedPrevious = committedPrevious)
    }

    /**
     * Takes the pending action back at [nowElapsedMs], consuming it either
     * way: a second undo without a new action restores nothing, and an undo
     * that arrives after the window commits instead of restoring.
     */
    fun undo(nowElapsedMs: Long): UndoResult<T> {
        val current = pending ?: return UndoResult.NothingPending
        pending = null
        return if (current.isUndoableAt(nowElapsedMs)) {
            UndoResult.Restored(current.action)
        } else {
            UndoResult.Expired(current.action)
        }
    }

    /**
     * Commits the pending action when its window has passed at
     * [nowElapsedMs], returning it once; null while it is still undoable or
     * when nothing is pending. A reading before the offer time — a different
     * clock source, which monotonic time never does on its own — also
     * commits: when in doubt the action stands and no snapshot is kept.
     */
    fun expire(nowElapsedMs: Long): T? {
        val current = pending ?: return null
        if (current.isUndoableAt(nowElapsedMs)) return null
        pending = null
        return current.action
    }

    /**
     * Commits the pending action now, whatever is left of its window: the
     * snackbar was swiped away, another surface took over, the profile or
     * mode changed. Returns it once, or null when nothing was pending.
     */
    fun dismiss(): T? {
        val current = pending ?: return null
        pending = null
        return current.action
    }

    /**
     * The pending undo at [nowElapsedMs], or null when there is none or its
     * window has passed. Looking consumes nothing and commits nothing; the
     * caller still owes an [expire] or [dismiss] to hand the committed
     * action back exactly once.
     */
    fun pendingAt(nowElapsedMs: Long): PendingUndo<T>? = pending?.takeIf { it.isUndoableAt(nowElapsedMs) }

    companion object {
        /**
         * Ten seconds, the long snackbar duration: long enough to read at
         * 200% font and to reach the action one-handed or by TalkBack,
         * short enough that the snapshot never lingers.
         */
        const val DEFAULT_WINDOW_MS: Long = 10_000

        /** A minute at most, so a snapshot of the user's folders never outlives its snackbar by design. */
        const val MAX_WINDOW_MS: Long = 60_000

        /** The most members one folder snapshot holds, matching the mode model's entry cap. */
        const val MAX_FOLDER_MEMBERS: Int = 512
    }
}

/** A tracker for the model actions, refusing private and inexact snapshots. */
fun pendingUndoTracker(windowMs: Long = UndoTracker.DEFAULT_WINDOW_MS): UndoTracker<PendingUndoAction> =
    UndoTracker(windowMs = windowMs, refusal = { it.undoRefusalOrNull() })

/**
 * Why this snapshot may not be held, or null when it may. Private is checked
 * before shape, so a snapshot that is both reports the reason that matters.
 * Public so a flow that promises a confirmation can pre-check before its
 * write instead of applying the action and only then discovering that undo
 * was refused; the tracker checks again on offer either way.
 */
fun PendingUndoAction.undoRefusalOrNull(): UndoRefusal? = when (this) {
    is PendingUndoAction.FolderDeleted -> refusalOrNull()
    is PendingUndoAction.AppHidden -> refusalOrNull()
    is PendingUndoAction.FavouriteRemoved -> refusalOrNull()
}

private fun PendingUndoAction.FolderDeleted.refusalOrNull(): UndoRefusal? = when {
    members.any { it.profileKind == ProfileKind.Private } -> UndoRefusal.PrivateEntry
    folderId <= 0 -> UndoRefusal.InvalidSnapshot
    favouritePosition != null && favouritePosition < 0 -> UndoRefusal.InvalidSnapshot
    members.size > UndoTracker.MAX_FOLDER_MEMBERS -> UndoRefusal.InvalidSnapshot
    members.any { it.isBlank() } -> UndoRefusal.InvalidSnapshot
    members.distinct().size != members.size -> UndoRefusal.InvalidSnapshot
    else -> null
}

private fun PendingUndoAction.AppHidden.refusalOrNull(): UndoRefusal? = when {
    entry.profileKind == ProfileKind.Private -> UndoRefusal.PrivateEntry
    entry.packageName.isBlank() || entry.activityName.isBlank() -> UndoRefusal.InvalidSnapshot
    newLevel == HiddenLevel.Shown || newLevel == previousLevel -> UndoRefusal.InvalidSnapshot
    else -> null
}

private fun PendingUndoAction.FavouriteRemoved.refusalOrNull(): UndoRefusal? = when {
    target.profileKind == ProfileKind.Private -> UndoRefusal.PrivateEntry
    target.isBlank() -> UndoRefusal.InvalidSnapshot
    slotPosition < 0 -> UndoRefusal.InvalidSnapshot
    folderMemberships.size > UndoTracker.MAX_FOLDER_MEMBERS -> UndoRefusal.InvalidSnapshot
    folderMemberships.any { it.folderId <= 0 || it.memberPosition < 0 } -> UndoRefusal.InvalidSnapshot
    folderMemberships.distinctBy { it.folderId }.size != folderMemberships.size -> UndoRefusal.InvalidSnapshot
    else -> null
}

private fun UndoTarget.isBlank(): Boolean = when (this) {
    is UndoTarget.App -> entry.packageName.isBlank() || entry.activityName.isBlank()
    is UndoTarget.Shortcut -> packageName.isBlank() || shortcutId.isBlank()
}
