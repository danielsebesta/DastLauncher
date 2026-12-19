package dev.sebesta.dastlauncher.feature.home

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.feature.apppopup.AppPopupEvent

sealed interface HomeFolderEvent : HomeEvent {
    data class Opened(val folderId: Long) : HomeFolderEvent

    data class Sheet(val event: AppPopupEvent) : HomeFolderEvent

    data class MembershipChanged(val app: AppEntry, val folderId: Long, val member: Boolean) : HomeFolderEvent

    data class Created(val app: AppEntry, val name: String) : HomeFolderEvent
}
