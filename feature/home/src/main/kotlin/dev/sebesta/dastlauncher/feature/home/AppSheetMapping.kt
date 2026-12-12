package dev.sebesta.dastlauncher.feature.home

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.HiddenLevel
import dev.sebesta.dastlauncher.data.apps.AppShortcut
import dev.sebesta.dastlauncher.feature.apppopup.AppPopupEvent
import dev.sebesta.dastlauncher.feature.apppopup.AppSheetContent
import dev.sebesta.dastlauncher.feature.apppopup.PopupShortcut
import dev.sebesta.dastlauncher.feature.apppopup.SheetCapabilities
import dev.sebesta.dastlauncher.feature.apppopup.Visibility

/**
 * The sheet's content for one entry. Home keeps neither folders, pinned shortcuts nor an icon picker yet, so the sheet
 * does not offer them. The sheet leaves out rename, hide and uninstall for the launcher's own entry by [packageName].
 */
internal fun AppEntry.toSheetContent(
    isFavourite: Boolean,
    isHomeApp: Boolean,
    shortcuts: List<AppShortcut>,
) = AppSheetContent(
    entryId = "${id.profileSerial}/${id.packageName}/${id.activityName}",
    shownName = label,
    systemLabel = systemLabel,
    profile = profileKind,
    workPaused = isProfilePaused,
    suspended = isSuspended,
    archived = isArchived,
    hidden = hiddenLevel != HiddenLevel.Shown,
    isNew = isNew,
    isFavourite = isFavourite,
    isSystemApp = isSystemApp,
    isHome = isHomeApp,
    visibility = hiddenLevel.toVisibility(),
    shortcuts = shortcuts.map { it.toPopupShortcut() },
    packageName = id.packageName,
    capabilities = SheetCapabilities(folders = false, pinShortcuts = false, changeIcon = false),
)

private fun AppShortcut.toPopupShortcut() = PopupShortcut(
    id = id,
    shortLabel = shortLabel,
    longLabel = longLabel,
    rank = rank,
    manifest = isManifest,
    enabled = isEnabled,
)

internal fun HiddenLevel.toVisibility(): Visibility = when (this) {
    HiddenLevel.Shown -> Visibility.Shown
    HiddenLevel.SearchOnly -> Visibility.SearchOnly
    HiddenLevel.Never -> Visibility.Never
}

private fun Visibility.toHiddenLevel(): HiddenLevel = when (this) {
    Visibility.Shown -> HiddenLevel.Shown
    Visibility.SearchOnly -> HiddenLevel.SearchOnly
    Visibility.Never -> HiddenLevel.Never
}

/**
 * What the user did in the sheet, as a home event for [app]. Null for what the sheet cannot offer here (folders,
 * pinning, widgets, icons), because [toSheetContent] leaves those out.
 */
internal fun AppPopupEvent.toHomeEvent(app: AppEntry): HomeEvent? = when (this) {
    AppPopupEvent.Close -> HomeEvent.AppOptionsDismissed

    is AppPopupEvent.LaunchApp,
    AppPopupEvent.OpenSuspended,
    AppPopupEvent.RestoreArchived,
    -> HomeEvent.AppLaunchRequested(app, bounds = null)

    is AppPopupEvent.LaunchShortcut -> HomeEvent.ShortcutLaunchRequested(app, shortcutId)

    AppPopupEvent.AppInfo -> HomeEvent.AppInfoRequested(app)

    AppPopupEvent.Uninstall -> HomeEvent.UninstallRequested(app)

    AppPopupEvent.SetAsHome -> HomeEvent.SetAsHomeRequested

    AppPopupEvent.TurnOnWork -> HomeEvent.WorkAppsPausedChanged(paused = false)

    AppPopupEvent.Undo -> HomeEvent.OptionsUndone

    AppPopupEvent.DismissNotice -> HomeEvent.OptionsNoticeDismissed

    else -> toLibraryEvent(app)
}

private fun AppPopupEvent.toLibraryEvent(app: AppEntry): HomeEvent? = when (this) {
    is AppPopupEvent.Favourite -> if (add) HomeEvent.AddFavourite(app) else HomeEvent.RemoveFavourite(app)
    is AppPopupEvent.Rename -> HomeEvent.Rename(app, name)
    AppPopupEvent.ResetName -> HomeEvent.Rename(app, label = "")
    is AppPopupEvent.Hide -> HomeEvent.Hide(app, visibility.toHiddenLevel())
    else -> null
}
