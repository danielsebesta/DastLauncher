package dev.sebesta.dastlauncher.feature.apppopup

/** What the user did in a sheet. The host launches, stores and closes; this module does not. */
sealed interface AppPopupEvent {
    /** Scrim, drag, predictive back, or the close button. */
    data object Close : AppPopupEvent

    data class LaunchApp(val entryId: String) : AppPopupEvent

    data class LaunchShortcut(val shortcutId: String) : AppPopupEvent

    data class LaunchMember(val memberId: String) : AppPopupEvent

    /** [add] true appends the entry to favourites; false removes it from favourites, not from folders. */
    data class Favourite(val entryId: String, val add: Boolean) : AppPopupEvent

    /** [pinned] false unpins the shortcut everywhere. */
    data class PinShortcut(val shortcutId: String, val pinned: Boolean) : AppPopupEvent

    data class FolderMembership(val folderId: String, val member: Boolean) : AppPopupEvent

    data class CreateFolder(val name: String) : AppPopupEvent

    data class Rename(val name: String) : AppPopupEvent

    data object ResetName : AppPopupEvent

    data object ChangeIcon : AppPopupEvent

    /** A choice from the icon picker. [IconChoice.System] clears the stored icon. */
    data class ChooseIcon(val choice: IconChoice) : AppPopupEvent

    data object ResetIcon : AppPopupEvent

    data class Hide(val visibility: Visibility) : AppPopupEvent

    data object AddWidget : AppPopupEvent

    data object AppInfo : AppPopupEvent

    data object Uninstall : AppPopupEvent

    data class CreateShortcut(val creationId: String) : AppPopupEvent

    data object SetAsHome : AppPopupEvent

    data object TurnOnWork : AppPopupEvent

    data object OpenSuspended : AppPopupEvent

    data object RestoreArchived : AppPopupEvent

    data object OpenOwningApp : AppPopupEvent

    data object RemoveFromFavourites : AppPopupEvent

    data class OpenMember(val memberId: String) : AppPopupEvent

    /** Close the member sheet and show the folder again. */
    data object BackToFolder : AppPopupEvent

    data class MoveMember(val memberId: String, val up: Boolean) : AppPopupEvent

    data class RemoveMember(val memberId: String) : AppPopupEvent

    data class CandidateMembership(val entryId: String, val member: Boolean) : AppPopupEvent

    data object ConfirmDeleteFolder : AppPopupEvent

    data object Undo : AppPopupEvent

    data object DismissNotice : AppPopupEvent

    /** "More options" in the row popup: replace it with the app sheet of the same entry. */
    data object MoreOptions : AppPopupEvent

    data class OpenNotification(val key: String) : AppPopupEvent

    data class DismissNotification(val key: String) : AppPopupEvent

    data class ClearNotifications(val keys: List<String>) : AppPopupEvent

    data class NotificationAction(val key: String, val actionId: String) : AppPopupEvent

    /**
     * The [text] typed into a card's inline reply field. The text is a reply draft and never leaves memory,
     * so [toString] prints only its length (spec §2.8 rule 36).
     */
    data class ReplyNotification(val key: String, val actionId: String, val text: String) : AppPopupEvent {
        override fun toString(): String = "ReplyNotification(textChars=${text.length})"
    }

    /** Allow on the sheet's notification-access prompt. The host opens the explanation, then system settings. */
    data object AllowNotificationAccess : AppPopupEvent

    /** Not now on the sheet's notification-access prompt. */
    data object DismissNotificationAccess : AppPopupEvent

    /** The Screen time row: open the system's per-app usage screen for this entry's package. */
    data object OpenScreenTime : AppPopupEvent

    /** The grant affordance on the Screen time row: open the system's usage-access settings. */
    data object GrantUsageAccess : AppPopupEvent

    /** The "Music app" switch: [marked] is the state the user asks for (parity M3). */
    data class SetMusicApp(val marked: Boolean) : AppPopupEvent

    /** The "Pause before opening" switch: [enabled] is the state the user asks for (parity T5). */
    data class SetPauseBeforeOpening(val enabled: Boolean) : AppPopupEvent

    /**
     * The "Popup content" page: [hidden] is the whole override the user asks for; empty restores the default
     * (parity P9).
     */
    data class SetPopupContent(val hidden: Set<PopupContentBlock>) : AppPopupEvent

    /**
     * "Don't suggest this app": the entry leaves Home's suggested rows for good (parity H5). The host stores the
     * dismissal; the sheet itself keeps nothing.
     */
    data object DismissSuggestion : AppPopupEvent
}
