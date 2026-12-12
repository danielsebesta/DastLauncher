package dev.sebesta.dastlauncher.feature.home.popup

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.data.shortcuts.AppShortcut
import dev.sebesta.dastlauncher.feature.apppopup.AppSheetContent
import dev.sebesta.dastlauncher.feature.apppopup.PopupShortcut
import dev.sebesta.dastlauncher.feature.apppopup.RowAnchor
import dev.sebesta.dastlauncher.feature.apppopup.RowPopupUiState
import dev.sebesta.dastlauncher.feature.apppopup.SheetCapabilities
import dev.sebesta.dastlauncher.feature.apppopup.ThumbSide
import dev.sebesta.dastlauncher.feature.home.HomeRowPopup
import dev.sebesta.dastlauncher.feature.home.ui.rowId
import dev.sebesta.dastlauncher.feature.home.data.ThumbSide as HomeThumbSide

/**
 * Builds the popup from the entry as the index has it now, so a paused work profile that resumes, or an app that
 * becomes suspended, changes the open popup without closing it.
 */
internal fun RowPopupSession.toHomeRowPopup(app: AppEntry, isHomeApp: Boolean, thumbSide: ThumbSide) = HomeRowPopup(
    app = app,
    bounds = bounds,
    ui = RowPopupUiState(
        content = app.toSheetContent(shortcuts, isHomeApp),
        anchor = RowAnchor(bounds.left, bounds.top, bounds.right, bounds.bottom),
        notifications = notifications,
        thumbSide = thumbSide,
        notice = notice,
    ),
)

internal fun HomeThumbSide.toPopup(): ThumbSide = when (this) {
    HomeThumbSide.Left -> ThumbSide.Left
    HomeThumbSide.Right -> ThumbSide.Right
}

// Pinned shortcuts are not favourites yet, so the rows carry no "Add to favourites" button.
private fun AppEntry.toSheetContent(shortcuts: List<AppShortcut>, isHomeApp: Boolean) = AppSheetContent(
    entryId = rowId(id),
    shownName = label,
    systemLabel = label,
    packageName = id.packageName,
    profile = profileKind,
    workPaused = isProfilePaused,
    suspended = isSuspended,
    archived = isArchived,
    isNew = isNew,
    isSystemApp = isSystemApp,
    isHome = isHomeApp,
    capabilities = SheetCapabilities(folders = false, pinShortcuts = false, changeIcon = false),
    shortcuts = shortcuts.filter { it.isManifest || it.isDynamic }.map(AppShortcut::toPopupShortcut),
)

private fun AppShortcut.toPopupShortcut() = PopupShortcut(
    id = id,
    shortLabel = shortLabel,
    longLabel = longLabel,
    rank = rank,
    manifest = isManifest,
    enabled = isEnabled,
    pinned = isPinned,
)
