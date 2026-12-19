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
    /** The Home button or gesture while home is open. */
    data object HomePressed : HomeEvent

    /** A swipe up on home at rest, the action button or the "Search" action: the host shows search. */
    data object OpenSearchRequested : HomeEvent

    /** The Dast Button's camera action: the host opens the default still-image camera. */
    data object CameraRequested : HomeEvent

    /** No app could take the camera intent; home shows why. */
    data object CameraUnavailable : HomeEvent

    /** The Dast Button's flashlight action: home switches the torch to the other state. */
    data object FlashlightRequested : HomeEvent

    /** The Dast Button's notification summary action: the host opens the glance header's summary sheet (N5). */
    data object NotificationSummaryRequested : HomeEvent

    /** The Dast Button's calculator, alarms or calendar action: the host starts the default app for [action]. */
    data class SystemAppRequested(val action: DastButtonAction) : HomeEvent

    /** No app took the system intent of a Dast Button action; home shows why. */
    data object SystemAppUnavailable : HomeEvent

    /** A long-press on the Dast Button: home shows its quick pick, the list of what a tap or a swipe up does. */
    data object DastButtonChooserRequested : HomeEvent

    data object DastButtonChooserDismissed : HomeEvent

    /** A row of the quick pick: [action] becomes the action of [slot] at once. */
    data class DastButtonPicked(val slot: DastButtonSlot, val action: DastButtonAction) : HomeEvent

    /** The Dast Button's app shortcut action: home starts it, or opens its app when the shortcut is gone. */
    data class DastShortcutRequested(val action: DastButtonAction.Shortcut) : HomeEvent

    /** The A–Z list opened over home or closed; while it is open a Home press closes it and runs no binding. */
    data class AppListOpenChanged(val open: Boolean) : HomeEvent

    /** A swipe down on home at rest, or the "Notifications" action: the host asks the system for the shade. */
    data object NotificationShadeRequested : HomeEvent

    /** The shade call failed; home shows why (gestures spec rule 41). */
    data object NotificationShadeUnavailable : HomeEvent

    /** A gesture bound to Quick settings: the host asks the system for quick settings. */
    data object QuickSettingsRequested : HomeEvent

    /** The quick-settings call failed; home shows why (gestures spec rule 41). */
    data object QuickSettingsUnavailable : HomeEvent

    /** A gesture bound to Lock screen (rail double-tap, empty-space double-tap or swipe-up). */
    data object LockScreenRequested : HomeEvent

    /** A gesture bound to Open an app. */
    data class BoundAppRequested(val action: GestureAction.OpenApp) : HomeEvent

    /** The lock service is off, so a Lock screen binding could not run; home shows why. */
    data object ScreenLockUnavailable : HomeEvent

    /** A touch on home ended; it breaks the Home-press settle (gestures spec rule 13.3). */
    data object TouchEnded : HomeEvent

    /** The column reached its start or left it; reaching the start breaks the settle (rule 13.3). */
    data class ColumnAtRestChanged(val atRest: Boolean) : HomeEvent

    /** An overlay the host owns (search) is above home, or closed; closing it breaks the settle (rule 13.3). */
    data class SearchCoveredChanged(val covered: Boolean) : HomeEvent

    /** Empty-space long-press at rest: opens the home menu (gestures r17–20). */
    data object HomeMenuRequested : HomeEvent

    /** "Mode: …" in the home menu: open the radio sheet of Automatic and every mode (D9). */
    data object ModeSwitcherRequested : HomeEvent

    /** The mode switcher sheet was dismissed without choosing. */
    data object ModeSwitcherDismissed : HomeEvent

    /**
     * A switcher radio chosen: pin [modeId] until Automatic is chosen, or
     * return to automatic when null (D10). An id naming no mode is ignored.
     */
    data class ModeChosen(val modeId: String?) : HomeEvent

    /**
     * The one inexact schedule-boundary alarm fired (D13): re-evaluate which
     * mode is active. The receiver that sends this is host wiring; home
     * itself never polls.
     */
    data object ModeBoundaryReached : HomeEvent

    /**
     * A foreground NFC tag tap (D8). The tag id is compared in memory only:
     * never stored by home, never logged, and [toString] is redacted.
     */
    data class ModeNfcTagTapped(val tagId: String) : HomeEvent {
        override fun toString(): String = "ModeNfcTagTapped(count=1)"
    }

    /**
     * Edit favourites moved the underlying row at [fromIndex] to [toIndex].
     * Distinct from the column drag's Reorder, which a mode overlay refuses:
     * the sheet edits the user's own rows even while a mode shows its list.
     */
    data class EditFavouritesMove(val fromIndex: Int, val toIndex: Int) : HomeEvent

    /** The home menu sheet was dismissed. */
    data object HomeMenuDismissed : HomeEvent

    /** The Dast Button's Quick actions action: home shows the sheet of actions (parity X5). */
    data object CornerActionsRequested : HomeEvent

    /** The corner quick-action sheet was dismissed. */
    data object CornerActionsDismissed : HomeEvent

    /** "Add widget" / "Widgets" in a home sheet or the TalkBack action: the host opens the widget picker. */
    data object AddWidgetRequested : HomeEvent

    /**
     * "App list" in the home menu or the corner sheet: open the A–Z list the same way the TalkBack action
     * does. HomeContent jumps the column; the view model only tracks overlay settle.
     */
    data object OpenAppListRequested : HomeEvent

    /**
     * "Edit favourites" in the home menu: return focus to the favourites block (same as the glance menu's
     * go-to-favourites). There is no separate editor mode yet — H4 drag is the edit path.
     */
    data object EditFavouritesRequested : HomeEvent

    /** "Wallpaper" in the home menu: the host opens the system wallpaper chooser (gestures r18). */
    data object WallpaperRequested : HomeEvent

    /** The "Settings" row at the end of the app list: the host shows settings. */
    data object OpenSettingsRequested : HomeEvent

    data class AppLaunchRequested(val app: AppEntry, val bounds: SourceBounds?) : HomeEvent

    /**
     * A tap on the newest notification under [app]'s row: its own intent fires when it has one, and only then is
     * the app not launched (notifications spec rule 17).
     */
    data class NotificationPreviewTapped(
        val app: AppEntry,
        val key: String,
        val bounds: SourceBounds?,
    ) : HomeEvent {
        /** The key is notification content's identifier, so it never prints (spec §2.8). */
        override fun toString(): String = "NotificationPreviewTapped(app=${app.label}, bounds=$bounds)"
    }

    /** "Dismiss preview" on a favourite row: cancels that notification in the system. */
    data class NotificationPreviewDismissed(val key: String) : HomeEvent {
        override fun toString(): String = "NotificationPreviewDismissed"
    }

    data class AppOptionsRequested(val app: AppEntry) : HomeEvent

    /** A tap on a shortcut row (favourite, folder member or list row), with the row's bounds for the start. */
    data class ShortcutRowLaunchRequested(val shortcut: HomeShortcut, val bounds: SourceBounds?) : HomeEvent

    /** A long-press or swipe on a shortcut row: open its Shortcut sheet. There is no Row popup for it. */
    data class ShortcutOptionsRequested(
        val shortcut: HomeShortcut,
        val origin: ShortcutSheetOriginState = ShortcutSheetOriginState.Home,
    ) : HomeEvent

    data object ShortcutOptionsDismissed : HomeEvent

    /** An action chosen in the Shortcut sheet, by its stable name in [ShortcutSheetActionName]. */
    data class ShortcutSheetActionChosen(val action: ShortcutSheetActionName) : HomeEvent

    /** The Shortcut sheet's rename: blank [label] returns the shortcut to its system name. */
    data class ShortcutRename(val label: String) : HomeEvent

    /** "Undo" in the undo snackbar: restore the one pending snapshot, whichever action it holds. */
    data object UndoTapped : HomeEvent

    /** The Shortcut sheet's Folder page: [member] is the state the user asks for in folder [folderId]. */
    data class ShortcutFolderMembershipChanged(val folderId: Long, val member: Boolean) : HomeEvent

    /** The Shortcut sheet's Folder page: create a folder named [name] holding the shortcut. */
    data class ShortcutFolderCreated(val name: String) : HomeEvent

    data class AppOptionsRequestedById(val appId: AppEntryId) : HomeEvent

    /** The row swipe toward the thumb edge, or "Notifications and shortcuts": open the Row popup out of [bounds]. */
    data class RowPopupRequested(val app: AppEntry, val bounds: SourceBounds) : HomeEvent

    data object RowPopupDismissed : HomeEvent

    /** What the user chose in the open Row popup, other than launching, "More options" and closing. */
    data class RowPopupEvent(val event: AppPopupEvent) : HomeEvent

    /** A notification card action in the open App sheet. Its payload stays in memory and out of logs. */
    data class AppSheetNotificationEvent(val event: AppPopupEvent) : HomeEvent {
        override fun toString(): String = "AppSheetNotificationEvent"
    }

    data object AppOptionsDismissed : HomeEvent

    /** The app sheet's favourite action: the row is appended to the end of the block. */
    data class AddFavourite(val app: AppEntry) : HomeEvent

    data class RemoveFavourite(val app: AppEntry) : HomeEvent

    /** The app sheet's hide action: [level] is what the user chose. A hidden favourite stays a favourite. */
    data class Hide(val app: AppEntry, val level: HiddenLevel) : HomeEvent

    /** The app sheet's rename action: blank [label] returns the app to its system name. */
    data class Rename(val app: AppEntry, val label: String) : HomeEvent

    /**
     * The app sheet's icon picker. [PerAppIconChoice.Automatic] clears the stored choice so the
     * resolver follows icon packs and the platform icon again.
     */
    data class ChangeAppIcon(val app: AppEntry, val choice: PerAppIconChoice) : HomeEvent

    /** "Done" or a dismissal of the Edit favourites sheet. */
    data object EditFavouritesDismissed : HomeEvent

    /** A moved favourite row, counted over the whole favourites block: the two positions the user moved between. */
    data class Reorder(val fromIndex: Int, val toIndex: Int) : HomeEvent

    data class AppInfoRequested(val app: AppEntry) : HomeEvent

    /** A row of the app sheet's shortcut block: [shortcutId] is the app's own id for it. */
    data class ShortcutLaunchRequested(val app: AppEntry, val shortcutId: String) : HomeEvent

    /** A shortcut row's pin button in the app sheet: [pinned] is the state the user asks for (app-popup rule 14). */
    data class SetShortcutPinned(val app: AppEntry, val shortcutId: String, val pinned: Boolean) : HomeEvent

    /** The Screen time row: the host opens the system's per-app usage screen for [app]'s package (parity P8). */
    data class OpenScreenTimeRequested(val app: AppEntry) : HomeEvent

    /** The grant affordance on the Screen time row: the host opens the system's usage-access settings. */
    data object GrantUsageAccessRequested : HomeEvent

    /** The "Music app" switch: [marked] is the state the user asks for (parity M3). */
    data class SetMusicApp(val app: AppEntry, val marked: Boolean) : HomeEvent

    /** The "Pause before opening" switch: [enabled] is the state the user asks for (parity T5). */
    data class SetPauseBeforeOpening(val app: AppEntry, val enabled: Boolean) : HomeEvent

    /**
     * The "Popup content" page: [hidden] is the whole override the user asks for; empty restores the default
     * (parity P9).
     */
    data class SetPopupContent(val app: AppEntry, val hidden: Set<PopupContentBlock>) : HomeEvent

    /** An open, dismiss or other action on the headphone music-app suggestion card (parity M3). */
    data class MusicSuggestionEvent(val event: MusicAppSuggestionEvent) : HomeEvent

    /** The app sheet's uninstall action: the system asks the user to confirm. */
    data class UninstallRequested(val app: AppEntry) : HomeEvent

    /**
     * "Undo" in the app sheet's notice. Only a pending hide answers it — the same one slot the
     * snackbar offers, through the same restore path; an unpin notice offers no undo (re-pinning
     * is one tap in the same sheet).
     */
    data object OptionsUndone : HomeEvent

    data object OptionsNoticeDismissed : HomeEvent

    /** The "Work apps" switch: [paused] is the state the user asks for. */
    data class WorkAppsPausedChanged(val paused: Boolean) : HomeEvent

    /** The private space's Lock or Unlock button: [locked] is the state the user asks for. */
    data class PrivateSpaceLockChanged(val locked: Boolean) : HomeEvent

    /** Show or hide the apps under the private header. The section opens expanded after each unlock. */
    data class PrivateSpaceExpandedChanged(val expanded: Boolean) : HomeEvent

    /** "Install apps" on an unlocked private space: the system's app-store chooser for that profile. */
    data object PrivateSpaceInstallApps : HomeEvent

    /** "Settings" on an unlocked private space, Android 16+: the system's private space settings. */
    data object PrivateSpaceSettings : HomeEvent

    /** "Turn on" in the "Work apps are paused" dialog: resume the profile, then open the tapped app. */
    data object PausedPromptConfirmed : HomeEvent

    data object PausedPromptDismissed : HomeEvent

    /** "Open anyway" on the usage-breaker pause screen: open the waiting app now. */
    data object UsageBreakerOpenAnyway : HomeEvent

    /** "Not now" on the usage-breaker pause screen: the waiting app does not open. */
    data object UsageBreakerNotNow : HomeEvent

    /** Home came to the foreground. */
    data object Started : HomeEvent

    /** Home left the foreground. */
    data object Stopped : HomeEvent

    data object RetryRequested : HomeEvent

    /** The not-home card's "Set as home": the host shows the system's home-role dialog. */
    data object SetAsHomeRequested : HomeEvent

    /** The not-home card's "Not now": it stays away until the next start. */
    data object NotHomeCardDismissed : HomeEvent

    /** A transport, open, hide or switch action on the media card. */
    data class MediaCardAction(val action: MediaCardEvent) : HomeEvent

    data object MessageShown : HomeEvent

    /** The recently installed card's "Dismiss" for [app]: this install stays off the card. */
    data class RecentlyInstalledDismissed(val app: AppEntry) : HomeEvent

    /** A suggestion row's dismiss action for [app]: this suggestion stays hidden for good. */
    data class SuggestionDismissed(val app: AppEntry) : HomeEvent

    /**
     * The rail teach hint's showing ended (parity O4): the user touched the rail or its loops ran out.
     * Home latches it for this start and counts it against the stored maximum.
     */
    data object RailTeachDismissed : HomeEvent
}

/** One Shortcut sheet action, named for the event that carries the choice. */
enum class ShortcutSheetActionName {
    Rename,
    Folder,
    OpenOwnerSheet,
    AddToFavourites,
    RemoveFromFolder,
    RemoveFromFavourites,
    RemoveFromList,
}
