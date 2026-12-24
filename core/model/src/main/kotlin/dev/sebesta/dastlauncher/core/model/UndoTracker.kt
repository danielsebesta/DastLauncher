package dev.sebesta.dastlauncher.core.model

data class PendingUndo<T>(
    val action: T,
    val offeredAtElapsedMs: Long,
    val windowMs: Long,
) {
    val expiresAtElapsedMs: Long
        get() = if (offeredAtElapsedMs > Long.MAX_VALUE - windowMs) {
            Long.MAX_VALUE
        } else {
            offeredAtElapsedMs + windowMs
        }

    fun isUndoableAt(nowElapsedMs: Long): Boolean = nowElapsedMs - offeredAtElapsedMs in 0..windowMs

    fun remainingMs(nowElapsedMs: Long): Long =
        (windowMs - (nowElapsedMs - offeredAtElapsedMs)).coerceIn(0, windowMs)

    override fun toString(): String = "PendingUndo(action=$action, windowMs=$windowMs)"
}

sealed interface UndoOfferResult<out T> {
    data class Accepted<T>(
        val pending: PendingUndo<T>,
        val committedPrevious: T?,
    ) : UndoOfferResult<T>

    data class Refused(val reason: UndoRefusal) : UndoOfferResult<Nothing>
}

sealed interface UndoResult<out T> {
    data class Restored<T>(val action: T) : UndoResult<T>

    data class Expired<T>(val committed: T) : UndoResult<T>

    data object NothingPending : UndoResult<Nothing>
}

class UndoTracker<T>(
    private val windowMs: Long = DEFAULT_WINDOW_MS,
    private val refusal: (T) -> UndoRefusal? = { null },
) {
    init {
        require(windowMs in 0..MAX_WINDOW_MS) { "windowMs out of range" }
    }

    private var pending: PendingUndo<T>? = null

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

    fun undo(nowElapsedMs: Long): UndoResult<T> {
        val current = pending ?: return UndoResult.NothingPending
        pending = null
        return if (current.isUndoableAt(nowElapsedMs)) {
            UndoResult.Restored(current.action)
        } else {
            UndoResult.Expired(current.action)
        }
    }

    fun expire(nowElapsedMs: Long): T? {
        val current = pending ?: return null
        if (current.isUndoableAt(nowElapsedMs)) return null
        pending = null
        return current.action
    }

    fun dismiss(): T? {
        val current = pending ?: return null
        pending = null
        return current.action
    }

    fun pendingAt(nowElapsedMs: Long): PendingUndo<T>? = pending?.takeIf { it.isUndoableAt(nowElapsedMs) }

    companion object {
        const val DEFAULT_WINDOW_MS: Long = 10_000

        const val MAX_WINDOW_MS: Long = 60_000

        const val MAX_FOLDER_MEMBERS: Int = 512
    }
}

fun pendingUndoTracker(windowMs: Long = UndoTracker.DEFAULT_WINDOW_MS): UndoTracker<PendingUndoAction> =
    UndoTracker(windowMs = windowMs, refusal = { it.undoRefusalOrNull() })

fun PendingUndoAction.undoRefusalOrNull(): UndoRefusal? = when (this) {
    is PendingUndoAction.FolderDeleted -> refusalOrNull()

    is PendingUndoAction.AppHidden -> refusalOrNull()

    is PendingUndoAction.FavouriteRemoved -> refusalOrNull()

    is PendingUndoAction.SuggestionDismissed ->
        UndoRefusal.PrivateEntry.takeIf { entry.profileKind == ProfileKind.Private }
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
