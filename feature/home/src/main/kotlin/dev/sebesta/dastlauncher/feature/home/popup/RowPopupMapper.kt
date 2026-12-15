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

/**
 * Builds the popup from the entry as the index has it now, so a paused work profile that resumes, or an app that
 * becomes suspended, changes the open popup without closing it.
 */
internal fun RowPopupSession.toHomeRowPopup(
    app: AppEntry,
    isHomeApp: Boolean,
    thumbSide: ThumbSide,
    popupContent: PopupContentChoice = PopupContentChoice(),
) = HomeRowPopup(
    app = app,
    bounds = bounds,
    ui = RowPopupUiState(
        content = app.toSheetContent(shortcuts, isHomeApp, pinnedIds, sendingReplyKeys, popupContent),
        anchor = RowAnchor(bounds.left, bounds.top, bounds.right, bounds.bottom),
        notifications = notifications,
        thumbSide = thumbSide,
        notice = notice,
    ),
)

// The popup has no folder picker and no app-level favourite button; a shortcut's pin button writes the favourite
// row itself, so the rows only need the pinned state to draw their stars.
private fun AppEntry.toSheetContent(
    shortcuts: List<AppShortcut>,
    isHomeApp: Boolean,
    pinnedIds: Set<String>,
    sendingReplyKeys: Set<String>,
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
    isNew = isNew,
    canUninstall = canBeUninstalled,
    isHome = isHomeApp,
    // App-popup rule 23 puts the icon picker on the app sheet. The row popup does not offer it.
    capabilities = SheetCapabilities(
        folders = false,
        pinShortcuts = profileKind != ProfileKind.Private,
        changeIcon = false,
    ),
    shortcuts = shortcuts.filter { it.isManifest || it.isDynamic }.map { it.toPopupShortcut(pinnedIds) },
    sendingReplyKeys = sendingReplyKeys,
    popupContent = popupContent,
)

private fun AppShortcut.toPopupShortcut(pinnedIds: Set<String>) = PopupShortcut(
    id = id,
    shortLabel = shortLabel,
    longLabel = longLabel,
    rank = rank,
    manifest = isManifest,
    enabled = isEnabled,
    pinned = isPinned || id in pinnedIds,
)
