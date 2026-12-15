package dev.sebesta.dastlauncher.feature.home.popup

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.data.shortcuts.AppShortcut
import dev.sebesta.dastlauncher.feature.apppopup.RowNotification
import kotlinx.coroutines.Deferred

/**
 * True when the Row popup of [app] would hold only its header: no shortcut it lists, no notification, and no state
 * line or home-role line that explains the empty card. The swipe then opens the App sheet instead (decided by the
 * maintainer, 2026-12-14), so it always answers with something to do.
 */
internal fun rowPopupHasNothingToShow(
    app: AppEntry,
    isHost: Boolean,
    shortcuts: List<AppShortcut>,
    notifications: List<RowNotification>,
): Boolean = isHost &&
    notifications.isEmpty() &&
    !app.isProfilePaused &&
    !app.isSuspended &&
    !app.isArchived &&
    shortcuts.none { it.isEnabled && (it.isManifest || it.isDynamic) }

/** The cards the popup opens with, or null while the store has not answered yet. */
internal suspend fun popupFirstCards(cards: Deferred<List<RowNotification>>?): List<RowNotification>? = when {
    cards == null -> emptyList()
    cards.isCompleted -> cards.await()
    else -> null
}

/** True when everything is known and there is nothing to show, so the App sheet opens instead (rule 55). */
internal fun popupOpensToSheet(
    app: AppEntry,
    isHost: Boolean,
    readShortcuts: Boolean,
    first: List<AppShortcut>?,
    firstCards: List<RowNotification>?,
): Boolean =
    (first != null || !readShortcuts) && firstCards != null &&
        rowPopupHasNothingToShow(app, isHost, first.orEmpty(), firstCards)
