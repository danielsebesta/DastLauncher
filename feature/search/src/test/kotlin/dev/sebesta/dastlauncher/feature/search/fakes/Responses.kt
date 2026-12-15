package dev.sebesta.dastlauncher.feature.search.fakes

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.AppIndex
import dev.sebesta.dastlauncher.core.model.AppIndexStatus
import dev.sebesta.dastlauncher.core.model.AppSection
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.data.search.CommandResult
import dev.sebesta.dastlauncher.data.search.EntryResult
import dev.sebesta.dastlauncher.data.search.ResultBlock
import dev.sebesta.dastlauncher.data.search.SearchEntry
import dev.sebesta.dastlauncher.data.search.SearchResponse
import dev.sebesta.dastlauncher.data.search.SearchResult
import dev.sebesta.dastlauncher.data.search.SearchSource
import dev.sebesta.dastlauncher.data.search.ToolResult
import dev.sebesta.dastlauncher.data.search.TypedValueResult
import dev.sebesta.dastlauncher.data.search.WebResult
import dev.sebesta.dastlauncher.data.search.apps.PrivateSpaceSearchEntry
import dev.sebesta.dastlauncher.data.search.apps.toSearchId
import dev.sebesta.dastlauncher.data.search.command.SearchCommand
import dev.sebesta.dastlauncher.data.search.match.FieldMatch
import dev.sebesta.dastlauncher.data.search.match.FieldRole
import dev.sebesta.dastlauncher.data.search.match.MatchTier
import dev.sebesta.dastlauncher.data.search.settings.LauncherSettingsEntry
import dev.sebesta.dastlauncher.data.search.tools.CalculationError
import dev.sebesta.dastlauncher.data.search.tools.CalculatorResult
import dev.sebesta.dastlauncher.data.search.tools.ConversionLine
import dev.sebesta.dastlauncher.data.search.tools.ConversionResult
import dev.sebesta.dastlauncher.data.search.typed.TypedValue
import dev.sebesta.dastlauncher.data.search.typed.WebEngine
import dev.sebesta.dastlauncher.data.usage.UsageKey
import dev.sebesta.dastlauncher.data.usage.UsageKind

internal const val WORK_SERIAL = 10L

internal fun app(label: String, profile: ProfileKind = ProfileKind.Personal) = AppEntry(
    id = AppEntryId("test.${label.lowercase()}", "Main", if (profile == ProfileKind.Work) WORK_SERIAL else 0),
    label = label,
    profileKind = profile,
    section = label.take(1),
)

internal fun indexOf(vararg apps: AppEntry) = AppIndex(
    status = AppIndexStatus.Ready,
    sections = listOf(AppSection("A", apps.toList())),
    profiles = emptyList(),
    canPauseProfiles = true,
    privateSpace = null,
)

internal fun appResult(app: AppEntry, tier: MatchTier = MatchTier.Prefix) = EntryResult(
    SearchEntry(SearchSource.Apps, app.id.toSearchId(), app.label),
    FieldMatch(tier, FieldRole.Shown, 0, 0, 0, emptyList()),
    usageLevel = 0,
)

internal fun contactResult(name: String, number: String? = null, key: String = "petr") = EntryResult(
    SearchEntry(
        source = SearchSource.Contacts,
        id = "content://com.android.contacts/contacts/lookup/$key/1",
        title = name,
        subtitle = number,
        usageKey = UsageKey(UsageKind.Contact, key),
    ),
    FieldMatch(MatchTier.Prefix, FieldRole.Shown, 0, 0, 0, emptyList()),
    usageLevel = 0,
)

internal fun shortcutResult(label: String, appLabel: String, id: String = "0|com.example.mail|compose") = EntryResult(
    SearchEntry(
        source = SearchSource.Shortcuts,
        id = id,
        title = label,
        subtitle = appLabel,
        usageKey = UsageKey(UsageKind.Shortcut, id),
    ),
    FieldMatch(MatchTier.Prefix, FieldRole.Shown, 0, 0, 0, emptyList()),
    usageLevel = 0,
)

internal fun commandResult(command: SearchCommand = SearchCommand.OpenSettings) = CommandResult(command)

/** The synthetic Private Space result (app index rule 55); [id] is `private-space-unlock` or `-setup`. */
internal fun privateSpaceResult(id: String = PrivateSpaceSearchEntry.ID_UNLOCK) = EntryResult(
    PrivateSpaceSearchEntry.entry(id, "Private space", "Soukromý prostor"),
    FieldMatch(MatchTier.Prefix, FieldRole.Shown, 0, 0, 0, emptyList()),
    usageLevel = 0,
)

internal fun settingsResult(title: String = "DastLauncher settings") = EntryResult(
    LauncherSettingsEntry.entry(title, "Nastavení DastLauncheru"),
    FieldMatch(MatchTier.WordStart, FieldRole.Shown, 0, 1, 12, emptyList()),
    usageLevel = 0,
)

internal val duckDuckGo = WebEngine.Defaults.first()

internal fun webResult(text: String) = WebResult(duckDuckGo, duckDuckGo.urlFor(text))

internal fun webResultNone() = WebResult(WebEngine.None, null)

internal fun calculation(expression: String, text: String) = ToolResult.Calculation(
    CalculatorResult.Value(expression, text),
)

internal fun booleanCalculation(expression: String, value: Boolean) = ToolResult.Calculation(
    CalculatorResult.BooleanValue(expression, value),
)

internal fun failedCalculation(expression: String) =
    ToolResult.Calculation(CalculatorResult.Failure(expression, CalculationError.DivisionByZero))

internal fun conversion(quantity: String, vararg lines: ConversionLine) =
    ToolResult.Conversion(ConversionResult(quantity, lines.toList()))

internal fun typedValue(value: TypedValue) = TypedValueResult(value)

/** What the engine says for [text]. [bestMatch] counts as decided unless [final] is false. */
internal fun response(
    text: String,
    rows: Map<SearchSource, List<SearchResult>> = emptyMap(),
    chips: List<SearchResult> = listOf(webResult(text)),
    bestMatch: SearchResult? = null,
    final: Boolean = true,
) = SearchResponse(
    text = text,
    blocks = rows.map { (source, results) -> ResultBlock(source, results) },
    chips = chips,
    bestMatch = bestMatch,
    isBestMatchFinal = final,
    isComplete = final,
)
