package dev.sebesta.dastlauncher.feature.search.preview

import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.data.search.Availability
import dev.sebesta.dastlauncher.data.search.HiddenLevel
import dev.sebesta.dastlauncher.data.search.SearchSource
import dev.sebesta.dastlauncher.data.search.apps.PrivateSpaceSearchEntry
import dev.sebesta.dastlauncher.data.search.command.SearchCommand
import dev.sebesta.dastlauncher.data.search.settings.LauncherSettingsEntry
import dev.sebesta.dastlauncher.data.search.tools.BaseLine
import dev.sebesta.dastlauncher.data.search.tools.CalculatorResult
import dev.sebesta.dastlauncher.data.search.tools.ConversionLine
import dev.sebesta.dastlauncher.data.search.tools.ConversionResult
import dev.sebesta.dastlauncher.data.search.tools.TimeZoneResult
import dev.sebesta.dastlauncher.data.search.typed.TypedAction
import dev.sebesta.dastlauncher.data.search.typed.TypedValue
import dev.sebesta.dastlauncher.feature.search.SearchBody
import dev.sebesta.dastlauncher.feature.search.SearchUiState
import dev.sebesta.dastlauncher.feature.search.model.ActionChip
import dev.sebesta.dastlauncher.feature.search.model.FieldPosition
import dev.sebesta.dastlauncher.feature.search.model.SearchBanner
import dev.sebesta.dastlauncher.feature.search.model.SearchBlock
import dev.sebesta.dastlauncher.feature.search.model.SearchRow
import dev.sebesta.dastlauncher.feature.search.model.StoreApp

private const val PERSONAL_SERIAL = 0L
private const val WORK_SERIAL = 10L

internal object SearchPreviewData {
    private fun app(
        label: String,
        profile: ProfileKind = ProfileKind.Personal,
        availability: Availability = Availability.Available,
        hidden: HiddenLevel = HiddenLevel.Everywhere,
    ): SearchRow.App {
        val serial = if (profile == ProfileKind.Work) WORK_SERIAL else PERSONAL_SERIAL
        val packageName = "preview.${label.lowercase().replace(' ', '.')}"
        return SearchRow.App(AppEntryId(packageName, "Main", serial), label, profile, availability, hidden)
    }

    val maps = app("Maps")
    val mail = app("Mail", ProfileKind.Work, Availability.Paused)
    val frozen = app("Frozen", availability = Availability.Suspended)
    val music = app("Music")
    val calculator = app("Calculator")
    val camera = app("Camera")
    val messages = app("Messages")
    val vault = app("Vault", ProfileKind.Private)
    val hiddenNotes = app("Notes", hidden = HiddenLevel.SearchOnly)

    val duckDuckGo = ActionChip.Web("duckduckgo", "DuckDuckGo", "text", "https://duckduckgo.com/?q=text")
    val youTubeBang = ActionChip.Web(
        "bang:yt",
        "YouTube",
        "cats",
        "https://www.youtube.com/results?search_query=cats",
    )

    val empty = SearchUiState()

    val suggestions = SearchUiState(body = SearchBody.Idle(listOf(maps, messages, camera, music)))

    val recentlyInstalled = SearchUiState(
        body = SearchBody.Idle(suggestions = listOf(maps, messages), recentlyInstalled = listOf(camera, music)),
    )

    val recentlyOpenedApps = listOf(
        messages,
        calculator,
        camera,
        app("Docs", ProfileKind.Work),
        app("Voice Recorder"),
    )

    val recentlyOpened = SearchUiState(
        body = SearchBody.Idle(
            suggestions = listOf(maps),
            recentlyInstalled = listOf(music),
            recentlyOpened = recentlyOpenedApps,
        ),
    )

    val results = SearchUiState(
        text = "ma",
        body = SearchBody.Results(
            listOf(SearchBlock.Rows(SearchSource.Apps, listOf(maps, mail, messages, vault), hiddenCount = 3)),
        ),
        chips = listOf(duckDuckGo),
        bestMatchKey = maps.key,
        filters = listOf(SearchSource.Apps),
        store = StoreApp("Play Store"),
    )

    val resultsFieldAtTop = results.copy(fieldPosition = FieldPosition.Top)

    val suspendedApp = SearchUiState(
        text = "fr",
        body = SearchBody.Results(
            listOf(SearchBlock.Rows(SearchSource.Apps, listOf(frozen, maps))),
        ),
        chips = listOf(duckDuckGo),
        bestMatchKey = frozen.key,
        filters = listOf(SearchSource.Apps),
    )

    val calculation = SearchUiState(
        text = "200 + 15%",
        body = SearchBody.Results(
            listOf(
                SearchBlock.Rows(
                    SearchSource.Tools,
                    listOf(SearchRow.Calculation(CalculatorResult.Value("200 + 15%", "230"))),
                ),
            ),
        ),
        chips = listOf(duckDuckGo),
        bestMatchKey = SearchRow.CALCULATOR_KEY,
        filters = listOf(SearchSource.Tools),
    )

    val conversion = SearchUiState(
        text = "5 km to mi",
        body = SearchBody.Results(
            listOf(
                SearchBlock.Rows(
                    SearchSource.Tools,
                    listOf(
                        SearchRow.Conversion(
                            ConversionResult("5 km", listOf(ConversionLine("3.10686", "mi"))),
                        ),
                    ),
                ),
            ),
        ),
        chips = listOf(duckDuckGo),
        bestMatchKey = SearchRow.CONVERTER_KEY,
        filters = listOf(SearchSource.Tools),
    )

    val bases = SearchUiState(
        text = "0xF0 | 0x0F",
        body = SearchBody.Results(
            listOf(
                SearchBlock.Rows(
                    SearchSource.Tools,
                    listOf(
                        SearchRow.Calculation(
                            CalculatorResult.Bases(
                                "0xF0 | 0x0F",
                                listOf(
                                    BaseLine(radix = 10, digits = "255"),
                                    BaseLine(radix = 16, digits = "FF"),
                                    BaseLine(radix = 2, digits = "11111111"),
                                    BaseLine(radix = 8, digits = "377"),
                                ),
                            ),
                        ),
                    ),
                ),
            ),
        ),
        chips = listOf(duckDuckGo),
        bestMatchKey = SearchRow.CALCULATOR_KEY,
        filters = listOf(SearchSource.Tools),
    )

    val negativeBinary = SearchUiState(
        text = "~41",
        body = SearchBody.Results(
            listOf(
                SearchBlock.Rows(
                    SearchSource.Tools,
                    listOf(
                        SearchRow.Calculation(
                            CalculatorResult.Bases(
                                "~41",
                                listOf(
                                    BaseLine(radix = 10, digits = "-42"),
                                    BaseLine(radix = 16, digits = "FFFFFFFFFFFFFFD6"),
                                    BaseLine(radix = 2, digits = "1".repeat(56) + "11010110"),
                                    BaseLine(radix = 8, digits = "1777777777777777777726"),
                                ),
                            ),
                        ),
                    ),
                ),
            ),
        ),
        chips = listOf(duckDuckGo),
        bestMatchKey = SearchRow.CALCULATOR_KEY,
        filters = listOf(SearchSource.Tools),
    )

    val toolAboveApps = SearchUiState(
        text = "20*4",
        body = SearchBody.Results(
            listOf(
                SearchBlock.Rows(
                    SearchSource.Tools,
                    listOf(SearchRow.Calculation(CalculatorResult.Value("20*4", "80"))),
                ),
                SearchBlock.Rows(SearchSource.Apps, listOf(app("2048"))),
            ),
        ),
        chips = listOf(duckDuckGo),
        bestMatchKey = SearchRow.CALCULATOR_KEY,
        filters = listOf(SearchSource.Tools, SearchSource.Apps),
    )

    val timeZone = SearchUiState(
        text = "15:00 Tokyo",
        body = SearchBody.Results(
            listOf(
                SearchBlock.Rows(
                    SearchSource.Tools,
                    listOf(SearchRow.TimeZone(TimeZoneResult("15:00 Tokyo", "07:00", 1))),
                ),
            ),
        ),
        chips = listOf(duckDuckGo),
        bestMatchKey = SearchRow.TIME_ZONE_KEY,
        filters = listOf(SearchSource.Tools),
    )

    val bang = SearchUiState(
        text = "!yt cats",
        body = SearchBody.NoResults,
        chips = listOf(youTubeBang),
        bestMatchKey = youTubeBang.key,
    )

    val hiddenApp = SearchUiState(
        text = "notes",
        body = SearchBody.Results(
            listOf(SearchBlock.Rows(SearchSource.Apps, listOf(hiddenNotes))),
        ),
        chips = listOf(duckDuckGo),
        bestMatchKey = hiddenNotes.key,
        filters = listOf(SearchSource.Apps),
    )

    val noResults = SearchUiState(
        text = "zzqx",
        body = SearchBody.NoResults,
        chips = listOf(duckDuckGo),
        bestMatchKey = duckDuckGo.key,
        store = StoreApp(null),
    )

    val phoneNumber = TypedValue.PhoneNumber("777 123 456").let { number ->
        SearchUiState(
            text = number.number,
            body = SearchBody.NoResults,
            chips = listOf(TypedAction.Call, TypedAction.Message, TypedAction.AddContact)
                .map { ActionChip.Typed(it, number) } + duckDuckGo,
            bestMatchKey = ActionChip.Typed(TypedAction.Call, number).key,
        )
    }

    val permissionBanner = SearchUiState(
        text = "petr",
        body = SearchBody.Results(
            listOf(
                SearchBlock.Rows(SearchSource.Apps, listOf(app("Petrol"))),
                SearchBlock.Banner(SearchBanner.Contacts),
            ),
        ),
        chips = listOf(duckDuckGo),
        bestMatchKey = app("Petrol").key,
        filters = listOf(SearchSource.Apps),
    )

    val keyboardResults = SearchUiState(
        text = "ca",
        body = SearchBody.Results(
            listOf(
                SearchBlock.Rows(SearchSource.Apps, listOf(camera, app("Calendar"), calculator)),
                SearchBlock.Banner(SearchBanner.Contacts),
            ),
        ),
        chips = listOf(duckDuckGo),
        bestMatchKey = camera.key,
        filters = listOf(SearchSource.Apps),
    )

    val contactsAndShortcuts = SearchUiState(
        text = "pet",
        body = SearchBody.Results(
            listOf(
                SearchBlock.Rows(SearchSource.Apps, listOf(app("Petrol"))),
                SearchBlock.Rows(
                    SearchSource.Contacts,
                    listOf(
                        SearchRow.Contact(
                            "content://com.android.contacts/contacts/lookup/petr/1",
                            "Petr Novák",
                            "777 123 456",
                            null,
                        ),
                        SearchRow.Contact(
                            "content://com.android.contacts/contacts/lookup/petra/2",
                            "Petra Nováková",
                            null,
                            null,
                        ),
                    ),
                ),
                SearchBlock.Rows(
                    SearchSource.Shortcuts,
                    listOf(SearchRow.Shortcut("0|com.example.mail|compose", "Compose", "Mail", null)),
                ),
            ),
        ),
        chips = listOf(duckDuckGo),
        bestMatchKey = app("Petrol").key,
        filters = listOf(SearchSource.Apps, SearchSource.Contacts, SearchSource.Shortcuts),
    )

    val launcherSettingsRow = SearchRow.Settings(LauncherSettingsEntry.ID, "DastLauncher settings", null)

    val privateSpaceRow = SearchRow.PrivateSpace(PrivateSpaceSearchEntry.ID_UNLOCK, "Private space")

    val privateSpace = SearchUiState(
        text = "private space",
        body = SearchBody.Results(
            listOf(SearchBlock.Rows(SearchSource.Apps, listOf(privateSpaceRow))),
        ),
        bestMatchKey = privateSpaceRow.key,
        filters = listOf(SearchSource.Apps),
    )

    val launcherSettings = SearchUiState(
        text = "settings",
        body = SearchBody.Results(
            listOf(
                SearchBlock.Rows(SearchSource.Settings, listOf(launcherSettingsRow)),
            ),
        ),
        chips = listOf(duckDuckGo),
        bestMatchKey = launcherSettingsRow.key,
        filters = listOf(SearchSource.Settings),
    )

    val commandRow = SearchRow.Command(SearchCommand.OpenSettings)

    val command = SearchUiState(
        text = "/settings",
        body = SearchBody.Results(
            listOf(SearchBlock.Rows(SearchSource.Commands, listOf(commandRow))),
        ),
        bestMatchKey = commandRow.key,
        filters = listOf(SearchSource.Commands),
    )

    val commandDialog = command.copy(pendingCommand = SearchCommand.OpenSettings)

    val commandList = SearchUiState(
        text = "/",
        body = SearchBody.Results(
            listOf(SearchBlock.Rows(SearchSource.Commands, SearchCommand.entries.map { SearchRow.Command(it) })),
        ),
        chips = listOf(duckDuckGo),
        bestMatchKey = duckDuckGo.key,
        filters = listOf(SearchSource.Commands),
    )
}
