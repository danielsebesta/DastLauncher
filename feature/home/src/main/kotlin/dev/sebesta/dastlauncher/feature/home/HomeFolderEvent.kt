package dev.sebesta.dastlauncher.feature.home

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.feature.apppopup.AppPopupEvent

/** What happens to folders: the row that opens one, the Folder sheet and the App sheet's Folder picker. */
sealed interface HomeFolderEvent : HomeEvent {
    /** A folder row was tapped, long-pressed or swiped toward the thumb: its Folder sheet opens. */
    data class Opened(val folderId: Long) : HomeFolderEvent

    /** What the user did in the open Folder sheet. */
    data class Sheet(val event: AppPopupEvent) : HomeFolderEvent

    /** The App sheet's folder picker checked or unchecked a folder for [app]. */
    data class MembershipChanged(val app: AppEntry, val folderId: Long, val member: Boolean) : HomeFolderEvent

    /** The App sheet's "New folder": a folder named [name] is created with [app] as its first member. */
    data class Created(val app: AppEntry, val name: String) : HomeFolderEvent
}
