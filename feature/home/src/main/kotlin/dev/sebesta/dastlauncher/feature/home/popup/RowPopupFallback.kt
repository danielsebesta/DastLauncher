package dev.sebesta.dastlauncher.feature.home.popup

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.data.shortcuts.AppShortcut
import dev.sebesta.dastlauncher.feature.apppopup.RowNotification
import kotlinx.coroutines.Deferred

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

internal suspend fun popupFirstCards(cards: Deferred<List<RowNotification>>?): List<RowNotification>? = when {
    cards == null -> emptyList()
    cards.isCompleted -> cards.await()
    else -> null
}

internal fun popupOpensToSheet(
    app: AppEntry,
    isHost: Boolean,
    readShortcuts: Boolean,
    first: List<AppShortcut>?,
    firstCards: List<RowNotification>?,
): Boolean =
    (first != null || !readShortcuts) && firstCards != null &&
        rowPopupHasNothingToShow(app, isHost, first.orEmpty(), firstCards)
