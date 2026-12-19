package dev.sebesta.dastlauncher.feature.search

import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.data.apps.AppIndexRepository
import dev.sebesta.dastlauncher.data.apps.AppLauncher
import dev.sebesta.dastlauncher.data.search.CommandResult
import dev.sebesta.dastlauncher.data.search.EntryResult
import dev.sebesta.dastlauncher.data.search.SearchResult
import dev.sebesta.dastlauncher.data.search.SearchSource
import dev.sebesta.dastlauncher.data.search.ShortcutLauncher
import dev.sebesta.dastlauncher.data.search.ToolResult
import dev.sebesta.dastlauncher.data.search.TypedValueResult
import dev.sebesta.dastlauncher.data.search.WebResult
import dev.sebesta.dastlauncher.data.search.apps.searchableApps
import dev.sebesta.dastlauncher.data.search.apps.usageKey
import dev.sebesta.dastlauncher.data.search.settings.LauncherSettingsEntry
import dev.sebesta.dastlauncher.data.search.tools.CalculatorResult
import dev.sebesta.dastlauncher.data.usage.UsageKey
import dev.sebesta.dastlauncher.feature.search.data.ChipRunner
import dev.sebesta.dastlauncher.feature.search.data.ContactOpener
import dev.sebesta.dastlauncher.feature.search.data.LauncherSettingsOpener
import dev.sebesta.dastlauncher.feature.search.data.PrivateSpaceSearchOpener
import dev.sebesta.dastlauncher.feature.search.data.ResultCopier
import dev.sebesta.dastlauncher.feature.search.data.StoreSearch
import dev.sebesta.dastlauncher.feature.search.data.SystemSettingsOpener
import dev.sebesta.dastlauncher.feature.search.model.ActionChip
import dev.sebesta.dastlauncher.feature.search.model.SearchMessage
import dev.sebesta.dastlauncher.feature.search.ui.timeZoneDifferenceCopyText
import javax.inject.Inject

/**
 * Opens what a result row, a chip or the best match stands for: an app in its own profile, a contact in the contacts
 * app, a shortcut, the browser or the dialler. Search only decides what to do with the [SearchOutcome], so a tap and
 * Enter behave alike.
 */
internal class SearchOpener @Inject constructor(
    private val appIndex: AppIndexRepository,
    private val appLauncher: AppLauncher,
    private val contactOpener: ContactOpener,
    private val shortcutLauncher: ShortcutLauncher,
    private val copier: ResultCopier,
    private val chipRunner: ChipRunner,
    private val storeSearch: StoreSearch,
    private val launcherSettingsOpener: LauncherSettingsOpener,
    private val privateSpaceSearchOpener: PrivateSpaceSearchOpener,
    private val systemSettingsOpener: SystemSettingsOpener,
) {
    fun open(result: SearchResult, text: String): SearchOutcome = when (result) {
        is EntryResult -> openEntry(result)

        // Commands run only through the confirmation dialog, never straight from a result (parity S12).
        is CommandResult -> SearchOutcome.Kept(null)

        is ToolResult.Calculation -> when (val answer = result.result) {
            is CalculatorResult.Value -> copy(answer.text)
            is CalculatorResult.BooleanValue -> copyBoolean(answer.value)
            is CalculatorResult.Failure -> copy(null)
        }

        is ToolResult.Conversion -> copy(result.result.lines.firstOrNull()?.number)

        is ToolResult.TimeZone -> copy(result.result.time)

        is ToolResult.DateOffset -> copy(result.result.date.toString())

        is ToolResult.TimeZoneDifference -> copy(timeZoneDifferenceCopyText(result.result.minutes))

        is TypedValueResult -> run(ActionChip.Typed(result.value.actions.first(), result.value))

        is WebResult -> run(ActionChip.Web(result.engine.id, result.engine.name, text, result.url))
    }

    /** An app opens through its index entry, which carries the right profile; the row's label is for the message. */
    fun openApp(id: AppEntryId?, label: String): SearchOutcome {
        val app = appIndex.index.value.searchableApps().firstOrNull { it.id == id }
        if (app == null || !appLauncher.launch(app.id)) {
            if (id != null) appIndex.recheckPackage(id.packageName, id.profileSerial)
            return SearchOutcome.Kept(SearchMessage.AppUnavailable(label))
        }
        appIndex.markLaunched(app.id)
        return SearchOutcome.Opened(app.usageKey())
    }

    fun openContact(lookupUri: String, usageKey: UsageKey?): SearchOutcome =
        if (contactOpener.open(lookupUri)) SearchOutcome.Opened(usageKey) else nothingCanOpen()

    fun openShortcut(shortcutId: String, usageKey: UsageKey?): SearchOutcome =
        if (shortcutLauncher.start(shortcutId)) SearchOutcome.Opened(usageKey) else nothingCanOpen()

    /**
     * A settings row: DastLauncher's own settings in their own activity and task (settings spec rules 13, 14 and 69),
     * or the device screen the row stands for, through its public `Settings.ACTION_*` intent (search spec rule 11).
     */
    fun openSettings(id: String, usageKey: UsageKey?): SearchOutcome = when {
        id == LauncherSettingsEntry.ID -> launcherSettingsOpener.open()
        else -> systemSettingsOpener.open(id)
    }.let { opened -> if (opened) SearchOutcome.Opened(usageKey) else nothingCanOpen() }

    fun run(chip: ActionChip): SearchOutcome =
        if (chipRunner.run(chip)) SearchOutcome.Opened() else nothingCanOpen()

    fun openStore(query: String): SearchOutcome =
        if (storeSearch.open(query)) SearchOutcome.Opened() else nothingCanOpen()

    /** Copying keeps search open; Android 13 and later show their own confirmation (rule 54). */
    fun copy(text: String?): SearchOutcome =
        if (text != null && copier.copy(text)) SearchOutcome.Kept(SearchMessage.Copied) else SearchOutcome.Kept(null)

    private fun copyBoolean(value: Boolean): SearchOutcome =
        if (copier.copyBoolean(value)) SearchOutcome.Kept(SearchMessage.Copied) else SearchOutcome.Kept(null)

    /**
     * Routes the synthetic Private Space row (app index rule 55) to its unlock or setup flow, and every
     * other entry by its source.
     */
    private fun openEntry(result: EntryResult): SearchOutcome {
        privateSpaceSearchOpener.openIfSynthetic(result)?.let { return it }
        return when (result.source) {
            SearchSource.Apps -> openApp(appIndex.index.value.appIdOf(result), result.entry.title)

            SearchSource.Contacts -> openContact(result.id, result.entry.usageKey)

            SearchSource.Shortcuts -> openShortcut(result.id, result.entry.usageKey)

            SearchSource.Settings -> openSettings(result.id, result.entry.usageKey)

            SearchSource.Commands, SearchSource.Tools, SearchSource.Calendar, SearchSource.Files,
            SearchSource.TypedValues, SearchSource.Web,
            -> SearchOutcome.Kept(null)
        }
    }

    private fun nothingCanOpen() = SearchOutcome.Kept(SearchMessage.NothingCanOpen)
}
