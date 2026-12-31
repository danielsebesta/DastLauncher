package dev.sebesta.dastlauncher.feature.home.popup

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.data.shortcuts.AppShortcut
import dev.sebesta.dastlauncher.feature.apppopup.AppSheetContent
import dev.sebesta.dastlauncher.feature.apppopup.PopupContentChoice
import dev.sebesta.dastlauncher.feature.apppopup.PopupShortcut
import dev.sebesta.dastlauncher.feature.apppopup.RowAnchor
import dev.sebesta.dastlauncher.feature.apppopup.RowPopupUiState
import dev.sebesta.dastlauncher.feature.apppopup.SheetCapabilities
import dev.sebesta.dastlauncher.feature.home.HomeRowPopup
import dev.sebesta.dastlauncher.feature.home.ui.rowId

internal fun RowPopupSession.toHomeRowPopup(
    app: AppEntry,
    isHomeApp: Boolean,
    thumbSide: ThumbSide,
    popupContent: PopupContentChoice = PopupContentChoice(),
) = HomeRowPopup(
    app = app,
    bounds = bounds,
    ui = RowPopupUiState(
        content = app.toSheetContent(
            shortcuts,
            isHomeApp,
            pinnedIds,
            popupContent,
        ).copy(replies = replies, performed = performed),
        anchor = RowAnchor(bounds.left, bounds.top, bounds.right, bounds.bottom),
        notifications = notifications,
        thumbSide = thumbSide,
        notice = notice,
        reading = !shortcutsRead,
        outOfNotifications = hadNotifications && notifications.isEmpty() && shortcutsRead,
    ),
)

private fun AppEntry.toSheetContent(
    shortcuts: List<AppShortcut>,
    isHomeApp: Boolean,
    pinnedIds: Set<String>,
    popupContent: PopupContentChoice,
) = AppSheetContent(
    entryId = rowId(id),
    shownName = label,
    systemLabel = label,
    packageName = id.packageName,
    profile = profileKind,
    workPaused = isProfilePaused,
    suspended = isSuspended,
    archived = isArchived,
    canUninstall = canBeUninstalled,
    isHome = isHomeApp,
    capabilities = SheetCapabilities(
        folders = false,
        pinShortcuts = profileKind != ProfileKind.Private,
        changeIcon = false,
    ),
    shortcuts = shortcuts.filter { it.isManifest || it.isDynamic }.map { it.toPopupShortcut(pinnedIds) },
    popupContent = popupContent,
)

private fun AppShortcut.toPopupShortcut(pinnedIds: Set<String>) = PopupShortcut(
    id = id,
    shortLabel = shortLabel,
    longLabel = longLabel,
    rank = rank,
    manifest = isManifest,
    enabled = isEnabled,
    pinned = id in pinnedIds,
)
