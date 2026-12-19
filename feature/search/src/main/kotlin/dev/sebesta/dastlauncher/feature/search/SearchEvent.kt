package dev.sebesta.dastlauncher.feature.search

import dev.sebesta.dastlauncher.data.search.SearchSource
import dev.sebesta.dastlauncher.data.search.command.SearchCommand
import dev.sebesta.dastlauncher.feature.search.model.ActionChip
import dev.sebesta.dastlauncher.feature.search.model.SearchBanner
import dev.sebesta.dastlauncher.feature.search.model.SearchRow

internal sealed interface SearchEvent {
    data class Opened(val initialText: String) : SearchEvent

    data class TextChanged(val text: String, val composing: Boolean = false) : SearchEvent

    data object EnterPressed : SearchEvent

    data object CloseRequested : SearchEvent

    data object Left : SearchEvent

    data object CloseHandled : SearchEvent

    data object PermissionAnswered : SearchEvent

    data object PermissionBlocked : SearchEvent

    data object Resumed : SearchEvent

    data class FilterSelected(val source: SearchSource?) : SearchEvent

    data class BannerConfirmed(val banner: SearchBanner) : SearchEvent

    data class BannerDismissed(val banner: SearchBanner) : SearchEvent

    data object MessageShown : SearchEvent

    data class AppClicked(val app: SearchRow.App) : Acted

    data class ContactClicked(val contact: SearchRow.Contact) : Acted

    data class ShortcutClicked(val shortcut: SearchRow.Shortcut) : Acted

    data class SettingsClicked(val settings: SearchRow.Settings) : Acted

    data class SystemSettingClicked(val setting: SearchRow.SystemSetting) : Acted

    data class PrivateSpaceClicked(val row: SearchRow.PrivateSpace) : Acted

    data class ChipClicked(val chip: ActionChip) : Acted

    data class StoreSearchClicked(val text: String) : Acted

    data class ResultCopied(val text: String) : Acted

    sealed interface Acted : SearchEvent

    sealed interface MenuChange : SearchEvent {
        data class Contacts(val on: Boolean) : MenuChange

        data class Calculator(val on: Boolean) : MenuChange

        data class Suggestions(val on: Boolean) : MenuChange

        data class SwipeUp(val on: Boolean) : MenuChange

        data class Engine(val id: String) : MenuChange
    }

    data object PrivacyNoteConfirmed : SearchEvent

    data object PrivacyNoteDismissed : SearchEvent

    data class CommandClicked(val command: SearchCommand) : SearchEvent

    data class CommandConfirmed(val command: SearchCommand) : SearchEvent

    data object CommandCancelled : SearchEvent
}
