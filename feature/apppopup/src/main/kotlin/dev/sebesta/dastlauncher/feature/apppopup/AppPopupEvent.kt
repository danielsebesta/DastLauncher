package dev.sebesta.dastlauncher.feature.apppopup

import dev.sebesta.dastlauncher.core.model.NoticeRuleChange
import dev.sebesta.dastlauncher.core.model.NoticeSnooze
import dev.sebesta.dastlauncher.data.icons.conversion.IconConversion

sealed interface AppPopupEvent {
    data object Close : AppPopupEvent

    data class LaunchApp(val entryId: String) : AppPopupEvent

    data class LaunchShortcut(val shortcutId: String) : AppPopupEvent

    data class LaunchMember(val memberId: String) : AppPopupEvent

    data class Favourite(val entryId: String, val add: Boolean) : AppPopupEvent

    data class PinShortcut(val shortcutId: String, val pinned: Boolean) : AppPopupEvent

    data class FolderMembership(val folderId: String, val member: Boolean) : AppPopupEvent

    data class CreateFolder(val name: String) : AppPopupEvent

    data class Rename(val name: String) : AppPopupEvent

    data object ResetName : AppPopupEvent

    data object ChangeIcon : AppPopupEvent

    data class ChooseIcon(val choice: IconChoice) : AppPopupEvent

    data class AdjustIcon(val adjustment: IconConversion) : AppPopupEvent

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

    data object AddToFavourites : AppPopupEvent

    data object RemoveFromFavourites : AppPopupEvent

    data object RemoveFromFolder : AppPopupEvent

    data object RemoveFromList : AppPopupEvent

    data class OpenMember(val memberId: String) : AppPopupEvent

    data class OpenMemberPopup(val memberId: String, val row: RowAnchor, val held: Boolean = false) : AppPopupEvent

    data object ReleaseMemberPopup : AppPopupEvent

    data object FoldMemberPopup : AppPopupEvent

    data object BackToFolder : AppPopupEvent

    data class MoveMember(val memberId: String, val ontoId: String) : AppPopupEvent

    data class RemoveMember(val memberId: String) : AppPopupEvent

    data class CandidateMembership(val entryId: String, val member: Boolean) : AppPopupEvent

    data object ConfirmDeleteFolder : AppPopupEvent

    data object Undo : AppPopupEvent

    data object DismissNotice : AppPopupEvent

    data object MoreOptions : AppPopupEvent

    data class Snooze(val key: String, val duration: NoticeSnooze) : AppPopupEvent {
        override fun toString() = "Snooze(duration=$duration)"
    }

    data class RuleChanged(val change: NoticeRuleChange) : AppPopupEvent

    data class OpenNotification(val key: String) : AppPopupEvent

    data class DismissNotification(val key: String) : AppPopupEvent

    data class ClearNotifications(val keys: List<String>) : AppPopupEvent

    data class NotificationAction(val key: String, val actionId: String) : AppPopupEvent

    data class ReplyNotification(val key: String, val actionId: String, val text: String) : AppPopupEvent {
        override fun toString(): String = "ReplyNotification(textChars=${text.length})"
    }

    data object AllowNotificationAccess : AppPopupEvent

    data object DismissNotificationAccess : AppPopupEvent

    data object OpenScreenTime : AppPopupEvent

    data object GrantUsageAccess : AppPopupEvent

    data class SetMusicApp(val marked: Boolean) : AppPopupEvent

    data class SetPauseBeforeOpening(val enabled: Boolean) : AppPopupEvent

    data class SetPopupContent(val hidden: Set<PopupContentBlock>) : AppPopupEvent

    data object DismissSuggestion : AppPopupEvent

    data object ReorderFavourites : AppPopupEvent
}
