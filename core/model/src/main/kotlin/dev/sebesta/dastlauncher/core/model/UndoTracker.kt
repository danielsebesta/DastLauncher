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
 * Commit means the snapshot is dropped and the already-applied action
 * stands; the committed action is handed back so the caller can finish any
 * bookkeeping (for example re-reporting pinned shortcuts) exactly once.
 * Replacement commits the previous action the same way. A refused offer
 * changes nothing: an earlier pending undo stays undoable.
 *
 * Not thread-safe: confine it to one thread, as a ViewModel would.
 */

/** One action inside its undo window, offered at [offeredAtElapsedMs] on a monotonic clock. */
data class PendingUndo(
    val action: PendingUndoAction,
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
sealed interface UndoOfferResult {
    /**
     * The action is now the pending undo. [committedPrevious] is the action it
     * replaced, already committed, or null when there was none.
     */
    data class Accepted(
        val pending: PendingUndo,
        val committedPrevious: PendingUndoAction?,
    ) : UndoOfferResult

    /** Nothing was stored and any earlier pending undo is untouched. Keep the confirmation flow for this action. */
    data class Refused(val reason: UndoRefusal) : UndoOfferResult
}

/** The outcome of asking to undo. */
sealed interface UndoResult {
    /** Undo in time: write the inverse of [action] from its snapshot. */
    data class Restored(val action: PendingUndoAction) : UndoResult

    /** The window had already passed: [committed] stands, exactly as if it had expired unnoticed. */
    data class Expired(val committed: PendingUndoAction) : UndoResult

    /** There was nothing to undo. */
    data object NothingPending : UndoResult
}

class UndoTracker(
    private val windowMs: Long = DEFAULT_WINDOW_MS,
) {
    init {
        require(windowMs in 0..MAX_WINDOW_MS) { "windowMs out of range" }
    }

    private var pending: PendingUndo? = null

    /**
     * Holds [action] as the one pending undo from [nowElapsedMs], committing
     * whatever was pending before. Refuses, storing nothing and leaving any
     * earlier pending undo untouched, when undo is disabled, when the
     * snapshot names a Private Space entry, or when it could not restore
     * exactly.
     */
    fun offer(
        action: PendingUndoAction,
        nowElapsedMs: Long,
    ): UndoOfferResult {
        if (windowMs == 0L) return UndoOfferResult.Refused(UndoRefusal.Disabled)
        action.refusalOrNull()?.let { return UndoOfferResult.Refused(it) }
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
    fun undo(nowElapsedMs: Long): UndoResult {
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
    fun expire(nowElapsedMs: Long): PendingUndoAction? {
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
    fun dismiss(): PendingUndoAction? {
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
    fun pendingAt(nowElapsedMs: Long): PendingUndo? = pending?.takeIf { it.isUndoableAt(nowElapsedMs) }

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

/**
 * Why this snapshot may not be held, or null when it may. Private is checked
 * before shape, so a snapshot that is both reports the reason that matters.
 */
internal fun PendingUndoAction.refusalOrNull(): UndoRefusal? = when (this) {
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
