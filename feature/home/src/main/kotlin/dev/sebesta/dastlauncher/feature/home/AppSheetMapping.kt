package dev.sebesta.dastlauncher.feature.home

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.HiddenLevel
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.data.apps.AppShortcut
import dev.sebesta.dastlauncher.data.apps.libraryKey
import dev.sebesta.dastlauncher.data.icons.resolve.toPerAppIconChoice
import dev.sebesta.dastlauncher.data.library.PopupContentOverride
import dev.sebesta.dastlauncher.feature.apppopup.AppPopupEvent
import dev.sebesta.dastlauncher.feature.apppopup.AppSheetContent
import dev.sebesta.dastlauncher.feature.apppopup.FolderSummary
import dev.sebesta.dastlauncher.feature.apppopup.IconChoice
import dev.sebesta.dastlauncher.feature.apppopup.IconPickerModel
import dev.sebesta.dastlauncher.feature.apppopup.IconSelection
import dev.sebesta.dastlauncher.feature.apppopup.PopupContentBlock
import dev.sebesta.dastlauncher.feature.apppopup.PopupContentChoice
import dev.sebesta.dastlauncher.feature.apppopup.PopupShortcut
import dev.sebesta.dastlauncher.feature.apppopup.ReplyStatus
import dev.sebesta.dastlauncher.feature.apppopup.ScreenTimeInfo
import dev.sebesta.dastlauncher.feature.apppopup.SheetCapabilities
import dev.sebesta.dastlauncher.feature.apppopup.Visibility
import dev.sebesta.dastlauncher.data.library.PopupContentBlock as StoredPopupContentBlock

internal fun AppEntry.toSheetContent(
    isFavourite: Boolean,
    isHomeApp: Boolean,
    shortcuts: List<AppShortcut>,
    folders: List<FolderSummary> = emptyList(),
    iconPicker: IconPickerModel = IconPickerModel(),
    pinnedShortcutIds: Set<String> = emptySet(),
    screenTime: ScreenTimeInfo? = null,
    replies: Map<String, ReplyStatus> = emptyMap(),
    isMusicApp: Boolean = false,
    pauseBeforeOpening: Boolean = false,
    popupContent: PopupContentChoice = PopupContentChoice(),
    isSuggestion: Boolean = false,
) = AppSheetContent(
    entryId = "${id.profileSerial}/${id.packageName}/${id.activityName}",
    shownName = label,
    systemLabel = systemLabel,
    profile = profileKind,
    workPaused = isProfilePaused,
    suspended = isSuspended,
    archived = isArchived,
    hidden = hiddenLevel != HiddenLevel.Shown,
    isFavourite = isFavourite,
    canUninstall = canBeUninstalled,
    isHome = isHomeApp,
    hasCustomIcon = iconPicker.selection !is IconSelection.System,
    visibility = hiddenLevel.toVisibility(),
    shortcuts = shortcuts.map { it.toPopupShortcut(pinnedShortcutIds) },
    folders = folders,
    packageName = id.packageName,
    screenTime = screenTime,
    replies = replies,
    isMusicApp = isMusicApp,
    pauseBeforeOpening = pauseBeforeOpening,
    isSuggestion = isSuggestion,
    popupContent = popupContent,
    capabilities = SheetCapabilities(
        folders = profileKind != ProfileKind.Private,
        pinShortcuts = profileKind != ProfileKind.Private,
        changeIcon = allowsIconChange(),
    ),
    iconPicker = iconPicker,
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

internal fun AppPopupEvent.toHomeEvent(app: AppEntry): HomeEvent? = when (this) {
    AppPopupEvent.Close -> HomeEvent.AppOptionsDismissed

    is AppPopupEvent.LaunchApp,
    AppPopupEvent.OpenSuspended,
    AppPopupEvent.RestoreArchived,
    -> HomeEvent.AppLaunchRequested(app, bounds = null)

    is AppPopupEvent.LaunchShortcut -> HomeEvent.ShortcutLaunchRequested(app, shortcutId)

    is AppPopupEvent.PinShortcut,
    AppPopupEvent.OpenScreenTime,
    AppPopupEvent.GrantUsageAccess,
    is AppPopupEvent.SetMusicApp,
    is AppPopupEvent.SetPauseBeforeOpening,
    is AppPopupEvent.SetPopupContent,
    -> toAppSwitchEvent(app)

    AppPopupEvent.AppInfo -> HomeEvent.AppInfoRequested(app)

    AppPopupEvent.Uninstall -> HomeEvent.UninstallRequested(app)

    AppPopupEvent.SetAsHome -> HomeEvent.SetAsHomeRequested

    AppPopupEvent.TurnOnWork -> HomeEvent.WorkAppsPausedChanged(paused = false)

    AppPopupEvent.DismissSuggestion -> HomeEvent.SuggestionDismissed(app)

    AppPopupEvent.Undo -> HomeEvent.OptionsUndone

    AppPopupEvent.DismissNotice -> HomeEvent.OptionsNoticeDismissed

    is AppPopupEvent.OpenNotification,
    is AppPopupEvent.DismissNotification,
    is AppPopupEvent.ClearNotifications,
    is AppPopupEvent.NotificationAction,
    is AppPopupEvent.ReplyNotification,
    -> HomeEvent.AppSheetNotificationEvent(this)

    else -> toLibraryEvent(app)
}

private fun AppPopupEvent.toAppSwitchEvent(app: AppEntry): HomeEvent? = when (this) {
    is AppPopupEvent.PinShortcut -> HomeEvent.SetShortcutPinned(app, shortcutId, pinned)
    AppPopupEvent.OpenScreenTime -> HomeEvent.OpenScreenTimeRequested(app)
    AppPopupEvent.GrantUsageAccess -> HomeEvent.GrantUsageAccessRequested
    is AppPopupEvent.SetMusicApp -> HomeEvent.SetMusicApp(app, marked)
    is AppPopupEvent.SetPauseBeforeOpening -> HomeEvent.SetPauseBeforeOpening(app, enabled)
    is AppPopupEvent.SetPopupContent -> HomeEvent.SetPopupContent(app, hidden)
    else -> null
}

private fun AppPopupEvent.toLibraryEvent(app: AppEntry): HomeEvent? = when (this) {
    AppPopupEvent.ReorderFavourites -> HomeEvent.EditFavouritesRequested

    is AppPopupEvent.Favourite -> if (add) HomeEvent.AddFavourite(app) else HomeEvent.RemoveFavourite(app)

    is AppPopupEvent.FolderMembership ->
        folderId.toLongOrNull()?.let { HomeFolderEvent.MembershipChanged(app, it, member) }

    is AppPopupEvent.CreateFolder -> HomeFolderEvent.Created(app, name)

    is AppPopupEvent.Rename -> HomeEvent.Rename(app, name)

    AppPopupEvent.ResetName -> HomeEvent.Rename(app, label = "")

    is AppPopupEvent.Hide -> HomeEvent.Hide(app, visibility.toHiddenLevel())

    is AppPopupEvent.ChooseIcon -> app.iconChange(choice)

    is AppPopupEvent.AdjustIcon ->
        if (app.allowsIconChange()) HomeEvent.ChangeAppIcon(app, adjustment.toPerAppIconChoice()) else null

    AppPopupEvent.ResetIcon -> app.iconChange(IconChoice.System)

    else -> null
}

private fun AppEntry.iconChange(choice: IconChoice): HomeEvent? {
    if (!allowsIconChange()) return null
    val stored = choice.toStoredChoice() ?: return null
    return HomeEvent.ChangeAppIcon(this, stored)
}

internal fun List<PopupContentOverride>.choiceFor(app: AppEntry): PopupContentChoice {
    val hidden = firstOrNull { it.key == app.libraryKey() }?.hidden.orEmpty()
    return PopupContentChoice(hidden.mapTo(mutableSetOf(), ::toUiBlock))
}

internal fun toUiBlock(block: StoredPopupContentBlock): PopupContentBlock = when (block) {
    StoredPopupContentBlock.Widget -> PopupContentBlock.Widget
    StoredPopupContentBlock.Notifications -> PopupContentBlock.Notifications
    StoredPopupContentBlock.Shortcuts -> PopupContentBlock.Shortcuts
}

internal fun toStoredBlock(block: PopupContentBlock): StoredPopupContentBlock = when (block) {
    PopupContentBlock.Widget -> StoredPopupContentBlock.Widget
    PopupContentBlock.Notifications -> StoredPopupContentBlock.Notifications
    PopupContentBlock.Shortcuts -> StoredPopupContentBlock.Shortcuts
}
