package dev.sebesta.dastlauncher.feature.search

import dev.sebesta.dastlauncher.data.search.SearchSource
import dev.sebesta.dastlauncher.data.search.command.SearchCommand
import dev.sebesta.dastlauncher.feature.search.model.ActionChip
import dev.sebesta.dastlauncher.feature.search.model.SearchBanner
import dev.sebesta.dastlauncher.feature.search.model.SearchRow

internal sealed interface SearchEvent {
    /**
     * Search is on screen: it opens with a hardware key's character when there is one, and otherwise with the text of
     * the last search if that was less than thirty seconds ago (rules 1 and 5).
     */
    data class Opened(val initialText: String) : SearchEvent

    /**
     * The text changed, composing text included; every change starts a new run (rule 33). [composing] says whether the
     * keyboard is still making up a word, which holds auto-launch back (rule 40).
     */
    data class TextChanged(val text: String, val composing: Boolean = false) : SearchEvent

    /** Enter or the keyboard's action key: opens the best match, waiting for it if it is not decided yet. */
    data object EnterPressed : SearchEvent

    data object CloseRequested : SearchEvent

    /**
     * Search left the screen without a close request, as when the Home button closes it, and not for a configuration
     * change: what was typed is kept as a close keeps it (rule 5).
     */
    data object Left : SearchEvent

    /** The screen has closed; search forgets the request. */
    data object CloseHandled : SearchEvent

    /** The system dialog that a card's Allow opened has closed, so search reads the permission again (section 3). */
    data object PermissionAnswered : SearchEvent

    /**
     * The system no longer shows its own permission dialog, so the card's Allow has to open this app's settings page
     * instead (spec section 3).
     */
    data object PermissionBlocked : SearchEvent

    /** The screen is in front again, after the device settings may have changed a permission (rule 68). */
    data object Resumed : SearchEvent

    /** [source] is null for "All". */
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

    /** The app-store row was tapped; the store searches for [text]. */
    data class StoreSearchClicked(val text: String) : Acted

    /** A calculator or converter row was tapped; [text] is what it copies. */
    data class ResultCopied(val text: String) : Acted

    /** Something in the results was tapped: a row or a chip, which opens what it stands for (rule 31). */
    sealed interface Acted : SearchEvent

    /** A change from the field menu. Each value is what should be stored. */
    sealed interface MenuChange : SearchEvent {
        data class Contacts(val on: Boolean) : MenuChange

        data class Calculator(val on: Boolean) : MenuChange

        data class Suggestions(val on: Boolean) : MenuChange

        data class SwipeUp(val on: Boolean) : MenuChange

        data class Engine(val id: String) : MenuChange
    }

    /** The user allows the prompted engine to receive the typed text. */
    data object PrivacyNoteConfirmed : SearchEvent

    /** The user keeps the typed text on the device. */
    data object PrivacyNoteDismissed : SearchEvent

    /** A command row was tapped, or Enter opened it: the confirmation dialog asks before it runs (parity S12). */
    data class CommandClicked(val command: SearchCommand) : SearchEvent

    /** The user confirmed the command dialog; the host runs [command]. */
    data class CommandConfirmed(val command: SearchCommand) : SearchEvent

    /** The user dismissed the command dialog; the row stays and nothing runs. */
    data object CommandCancelled : SearchEvent
}
