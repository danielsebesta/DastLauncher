package dev.sebesta.dastlauncher.feature.home

import dev.sebesta.dastlauncher.core.gestures.GestureAction
import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.HiddenLevel
import dev.sebesta.dastlauncher.data.apps.SourceBounds
import dev.sebesta.dastlauncher.data.icons.resolve.PerAppIconChoice
import dev.sebesta.dastlauncher.data.settings.DastButtonAction
import dev.sebesta.dastlauncher.data.settings.DastButtonSlot
import dev.sebesta.dastlauncher.feature.apppopup.AppPopupEvent
import dev.sebesta.dastlauncher.feature.apppopup.PopupContentBlock
import dev.sebesta.dastlauncher.feature.mediacard.MediaCardEvent
import dev.sebesta.dastlauncher.feature.mediacard.MusicAppSuggestionEvent

sealed interface HomeEvent {
    data object HomePressed : HomeEvent

    data object OpenSearchRequested : HomeEvent

    data object CameraRequested : HomeEvent

    data object CameraUnavailable : HomeEvent

    data object FlashlightRequested : HomeEvent

    data object NotificationSummaryRequested : HomeEvent

    data class SystemAppRequested(val action: DastButtonAction) : HomeEvent

    data object SystemAppUnavailable : HomeEvent

    data object DastButtonChooserRequested : HomeEvent

    data object DastButtonChooserDismissed : HomeEvent

    data class DastButtonPicked(val slot: DastButtonSlot, val action: DastButtonAction) : HomeEvent

    data class DastShortcutRequested(val action: DastButtonAction.Shortcut) : HomeEvent

    data class AppListOpenChanged(val open: Boolean) : HomeEvent

    data object NotificationShadeRequested : HomeEvent

    data object NotificationShadeUnavailable : HomeEvent

    data object QuickSettingsRequested : HomeEvent

    data object QuickSettingsUnavailable : HomeEvent

    data object LockScreenRequested : HomeEvent

    data class BoundAppRequested(val action: GestureAction.OpenApp) : HomeEvent

    data object ScreenLockUnavailable : HomeEvent

    data object TouchEnded : HomeEvent

    data class ColumnAtRestChanged(val atRest: Boolean) : HomeEvent

    data class SearchCoveredChanged(val covered: Boolean) : HomeEvent

    data object HomeMenuRequested : HomeEvent

    data object ModeSwitcherRequested : HomeEvent

    data object ModeSwitcherDismissed : HomeEvent

    data class ModeChosen(val modeId: String?, val duration: java.time.Duration? = null) : HomeEvent

    data object ModeBoundaryReached : HomeEvent

    data class ModeNfcTagTapped(val tagId: String) : HomeEvent {
        override fun toString(): String = "ModeNfcTagTapped(count=1)"
    }

    data object HomeMenuDismissed : HomeEvent

    data object CornerActionsRequested : HomeEvent

    data object CornerActionsDismissed : HomeEvent

    data object AddWidgetRequested : HomeEvent

    data object OpenAppListRequested : HomeEvent

    data object EditFavouritesRequested : HomeEvent

    data object WallpaperRequested : HomeEvent

    data object OpenSettingsRequested : HomeEvent

    data class AppLaunchRequested(val app: AppEntry, val bounds: SourceBounds?) : HomeEvent

    data class NotificationPreviewTapped(
        val app: AppEntry,
        val key: String,
        val bounds: SourceBounds?,
    ) : HomeEvent {
        override fun toString(): String = "NotificationPreviewTapped(app=${app.label}, bounds=$bounds)"
    }

    data class NotificationPreviewDismissed(val key: String) : HomeEvent {
        override fun toString(): String = "NotificationPreviewDismissed"
    }

    data class AppOptionsRequested(val app: AppEntry) : HomeEvent

    data class ShortcutRowLaunchRequested(val shortcut: HomeShortcut, val bounds: SourceBounds?) : HomeEvent

    data class ShortcutOptionsRequested(
        val shortcut: HomeShortcut,
        val origin: ShortcutSheetOriginState = ShortcutSheetOriginState.Home,
    ) : HomeEvent

    data object ShortcutOptionsDismissed : HomeEvent

    data class ShortcutSheetActionChosen(val action: ShortcutSheetActionName) : HomeEvent

    data class ShortcutRename(val label: String) : HomeEvent

    data class ShortcutChangeIcon(val choice: PerAppIconChoice) : HomeEvent

    data object UndoTapped : HomeEvent

    data class ShortcutFolderMembershipChanged(val folderId: Long, val member: Boolean) : HomeEvent

    data class ShortcutFolderCreated(val name: String) : HomeEvent

    data class AppOptionsRequestedById(val appId: AppEntryId) : HomeEvent

    data class RowPopupRequested(
        val app: AppEntry,
        val bounds: SourceBounds,
        val held: Boolean = false,
    ) : HomeEvent

    data object RowPopupReleased : HomeEvent

    data object RowPopupDismissed : HomeEvent

    data class RowPopupEvent(val event: AppPopupEvent) : HomeEvent

    data class AppSheetNotificationEvent(val event: AppPopupEvent) : HomeEvent {
        override fun toString(): String = "AppSheetNotificationEvent"
    }

    data object AppOptionsDismissed : HomeEvent

    data class AddFavourite(val app: AppEntry) : HomeEvent

    data class RemoveFavourite(val app: AppEntry) : HomeEvent

    data class UntickFavourite(val app: AppEntry) : HomeEvent

    data class Hide(val app: AppEntry, val level: HiddenLevel) : HomeEvent

    data class Rename(val app: AppEntry, val label: String) : HomeEvent

    data class ChangeAppIcon(val app: AppEntry, val choice: PerAppIconChoice) : HomeEvent

    data object EditFavouritesDismissed : HomeEvent

    data class Reorder(val movedKey: String, val anchorKey: String) : HomeEvent
    data class AppInfoRequested(val app: AppEntry) : HomeEvent

    data class ShortcutLaunchRequested(val app: AppEntry, val shortcutId: String) : HomeEvent

    data class SetShortcutPinned(val app: AppEntry, val shortcutId: String, val pinned: Boolean) : HomeEvent

    data class OpenScreenTimeRequested(val app: AppEntry) : HomeEvent

    data object GrantUsageAccessRequested : HomeEvent

    data class SetMusicApp(val app: AppEntry, val marked: Boolean) : HomeEvent

    data class SetPauseBeforeOpening(val app: AppEntry, val enabled: Boolean) : HomeEvent

    data class SetPopupContent(val app: AppEntry, val hidden: Set<PopupContentBlock>) : HomeEvent

    data class MusicSuggestionEvent(val event: MusicAppSuggestionEvent) : HomeEvent

    data class UninstallRequested(val app: AppEntry) : HomeEvent

    data object OptionsUndone : HomeEvent

    data object OptionsNoticeDismissed : HomeEvent

    data class WorkAppsPausedChanged(val paused: Boolean) : HomeEvent

    data class PrivateSpaceLockChanged(val locked: Boolean) : HomeEvent

    data class PrivateSpaceExpandedChanged(val expanded: Boolean) : HomeEvent

    data object PrivateSpaceInstallApps : HomeEvent

    data object PrivateSpaceSettings : HomeEvent

    data object PausedPromptConfirmed : HomeEvent

    data object PausedPromptDismissed : HomeEvent

    data object UsageBreakerOpenAnyway : HomeEvent

    data object UsageBreakerNotNow : HomeEvent

    data object Started : HomeEvent

    data object Resumed : HomeEvent

    data object Stopped : HomeEvent

    data object ScreenTurnedOff : HomeEvent

    data object RetryRequested : HomeEvent

    data object SetAsHomeRequested : HomeEvent

    data object NotHomeCardDismissed : HomeEvent

    data class MediaCardAction(val action: MediaCardEvent, val bounds: SourceBounds? = null) : HomeEvent

    data object MessageShown : HomeEvent

    data class SuggestionDismissed(val app: AppEntry) : HomeEvent
}

enum class ShortcutSheetActionName {
    OpenOwnerSheet,
    AddToFavourites,
    RemoveFromFolder,
    RemoveFromFavourites,
    RemoveFromList,
}
