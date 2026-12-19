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

interface UndoRestorePort {
    suspend fun restore(action: PendingUndoAction): Boolean

    suspend fun committed(action: PendingUndoAction) = Unit
}

interface ShortcutUndoPort {
    suspend fun restore(key: ShortcutKey, snapshot: ShortcutSnapshot): Boolean

    suspend fun committed(key: ShortcutKey, snapshot: ShortcutSnapshot) = Unit
}

sealed interface ShortcutRemovalKind {
    data class FromFavourites(val listed: Boolean) : ShortcutRemovalKind

    data object FromList : ShortcutRemovalKind

    data object FromFolder : ShortcutRemovalKind
}

sealed interface HomePendingUndo {
    data class Model(val action: PendingUndoAction) : HomePendingUndo {
        override fun toString(): String = "HomePendingUndo.Model(action=$action)"
    }

    data class Shortcut(
        val key: ShortcutKey,
        val snapshot: ShortcutSnapshot,
        val removal: ShortcutRemovalKind,
    ) : HomePendingUndo {
        override fun toString(): String =
            "HomePendingUndo.Shortcut(profile=${key.profile}, removal=$removal, folders=${snapshot.folders.size})"
    }
}

enum class HomePendingUndoKind {
    Model,
    Shortcut,
}

sealed interface UndoOfferOutcome {
    data class Offered(
        val announcementKind: UndoAnnouncementKind,
        val label: String,
        val plan: UndoSnackbarPlan,
        val remainingMs: Long,
        val shortcutRemoval: ShortcutRemovalKind? = null,
    ) : UndoOfferOutcome

    data class Refused(val reason: UndoRefusal) : UndoOfferOutcome
}

sealed interface UndoTapOutcome {
    data class Restored(val announcementKind: UndoAnnouncementKind, val label: String) : UndoTapOutcome

    data class RestoreFailed(val announcementKind: UndoAnnouncementKind, val label: String) : UndoTapOutcome

    data object Expired : UndoTapOutcome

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

    val label: String? get() = pendingLabel

    val plan: UndoSnackbarPlan? get() = pendingPlan

    val pendingKind: HomePendingUndoKind?
        get() = when (tracker.pendingAt(clockMs())?.action) {
            is HomePendingUndo.Model -> HomePendingUndoKind.Model
            is HomePendingUndo.Shortcut -> HomePendingUndoKind.Shortcut
            null -> null
        }

    fun remainingMs(): Long {
        val now = clockMs()
        return tracker.pendingAt(now)?.remainingMs(now) ?: 0
    }

    suspend fun offer(action: PendingUndoAction, label: String, plan: UndoSnackbarPlan): UndoOfferOutcome =
        offer(HomePendingUndo.Model(action), label, plan)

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

    suspend fun expire() {
        tracker.expire(clockMs())?.let { committed ->
            clearPending()
            commit(committed)
        }
    }

    suspend fun dismiss() {
        tracker.dismiss()?.let { committed ->
            clearPending()
            commit(committed)
        }
    }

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
