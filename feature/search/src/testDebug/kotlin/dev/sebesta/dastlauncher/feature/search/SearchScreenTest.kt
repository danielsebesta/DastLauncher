package dev.sebesta.dastlauncher.feature.search

import android.content.Context
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.InputModeManager
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.swipeDown
import androidx.compose.ui.unit.Density
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.data.search.Availability
import dev.sebesta.dastlauncher.data.search.SearchSource
import dev.sebesta.dastlauncher.data.search.typed.TypedAction
import dev.sebesta.dastlauncher.data.search.typed.TypedValue
import dev.sebesta.dastlauncher.feature.search.model.ActionChip
import dev.sebesta.dastlauncher.feature.search.model.FieldTextRequest
import dev.sebesta.dastlauncher.feature.search.model.SearchBlock
import dev.sebesta.dastlauncher.feature.search.model.SearchRow
import dev.sebesta.dastlauncher.feature.search.preview.SearchPreviewData
import dev.sebesta.dastlauncher.feature.search.preview.SearchPreviewTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
internal class SearchScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val events = mutableListOf<SearchEvent>()
    private var inputMode: InputModeManager? = null

    private val context: Context = ApplicationProvider.getApplicationContext()

    private fun show(state: SearchUiState) {
        composeRule.setContent {
            inputMode = LocalInputModeManager.current
            SearchPreviewTheme { SearchScreen(state = state, onEvent = { events += it }) }
        }
    }

    @Test
    fun typingReportsEachChangeOfTheText() {
        show(SearchPreviewData.empty)
        composeRule.onNode(hasSetTextAction()).performTextInput("ma")
        composeRule.waitForIdle()

        assertEquals(listOf<SearchEvent>(SearchEvent.TextChanged(""), SearchEvent.TextChanged("ma")), events)
    }

    @Test
    fun aTextRequestFromTheViewModelIsPutIntoTheField() {
        show(SearchPreviewData.empty.copy(fieldText = FieldTextRequest("k")))
        composeRule.waitForIdle()

        assertTrue(SearchEvent.TextChanged("k") in events)
    }

    @Test
    fun theKeyboardActionKeyPressesEnter() {
        show(SearchPreviewData.results)
        composeRule.onNodeWithText("ma").performImeAction()

        assertTrue(SearchEvent.EnterPressed in events)
    }

    @Test
    fun aPullDownOnTheFieldOrOnResultsAtTheirStartClosesSearch() {
        show(SearchPreviewData.empty)
        composeRule.onNode(hasSetTextAction()).performTouchInput { swipeDown(startY = centerY, endY = centerY + 700f) }
        composeRule.waitForIdle()

        assertTrue(SearchEvent.CloseRequested in events)
    }

    @Test
    fun aShortPullKeepsSearchOpen() {
        show(SearchPreviewData.empty)
        composeRule.onRoot().performTouchInput {
            swipeDown(startY = centerY, endY = centerY + 40f, durationMillis = 600)
        }
        composeRule.waitForIdle()

        assertTrue(SearchEvent.CloseRequested !in events)
    }

    @Test
    fun theBackArrowClosesSearch() {
        show(SearchPreviewData.empty)
        composeRule.onNodeWithContentDescription("Close search").performClick()

        assertEquals(listOf<SearchEvent>(SearchEvent.CloseRequested), events.filter { it !is SearchEvent.TextChanged })
    }

    @Test
    fun anAppRowOpensItsAppAndOnlyTheBestMatchCarriesTheEnterMark() {
        show(SearchPreviewData.results)
        composeRule.onAllNodesWithContentDescription("Best match. Press Enter to open.", useUnmergedTree = true)
            .assertCountEquals(1)
        composeRule.onNodeWithText("Mail").performClick()

        val click = events.filterIsInstance<SearchEvent.AppClicked>().single()
        assertEquals("Mail", click.app.label)
    }

    @Test
    fun aLongPressOnAnAppResultRequestsOptionsBeforeTheFingerLifts() {
        val opened = mutableListOf<AppEntryId>()
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            SearchPreviewTheme {
                SearchScreen(
                    state = appResults("ma", listOf("Mail")),
                    onEvent = { events += it },
                    onOpenAppOptions = opened::add,
                )
            }
        }

        composeRule.onNodeWithText("Mail").performTouchInput { down(center) }
        composeRule.mainClock.advanceTimeBy(900)
        composeRule.mainClock.autoAdvance = true
        composeRule.waitForIdle()

        assertEquals(listOf(AppEntryId("test.mail", "Main", 0L)), opened)
        composeRule.onNodeWithText("Mail").performTouchInput { up() }
        composeRule.waitForIdle()
        assertTrue(events.none { it is SearchEvent.AppClicked })
    }

    @Test
    fun aContactRowOpensTheContactAndAShortcutRowStartsItsShortcut() {
        show(SearchPreviewData.contactsAndShortcuts)
        composeRule.onNodeWithText("Petr Novák").performClick()
        composeRule.onNodeWithText("Compose").performClick()

        val contact = events.filterIsInstance<SearchEvent.ContactClicked>().single()
        assertEquals("content://com.android.contacts/contacts/lookup/petr/1", contact.contact.lookupUri)
        val shortcut = events.filterIsInstance<SearchEvent.ShortcutClicked>().single()
        assertEquals("0|com.example.mail|compose", shortcut.shortcut.shortcutId)
    }

    @Test
    fun phoneActionsUseTheNamedContactsNumberWithoutOpeningTheContact() {
        show(SearchPreviewData.contactsAndShortcuts)
        composeRule.onNodeWithContentDescription("Call, Petr Novák", useUnmergedTree = true)
            .performTouchInput { click() }
        composeRule.onNodeWithContentDescription("Message, Petr Novák", useUnmergedTree = true)
            .performTouchInput { click() }
        composeRule.onNodeWithContentDescription("Call, Petra Nováková", useUnmergedTree = true).assertDoesNotExist()
        composeRule.onNodeWithContentDescription("Message, Petra Nováková", useUnmergedTree = true).assertDoesNotExist()

        val number = TypedValue.PhoneNumber("777 123 456")
        val actions = events.filterIsInstance<SearchEvent.ChipClicked>()
        assertEquals(
            listOf(ActionChip.Typed(TypedAction.Call, number), ActionChip.Typed(TypedAction.Message, number)),
            actions.map { it.chip },
        )
        assertFalse(actions.toString().contains(number.number))
        assertTrue(events.none { it is SearchEvent.ContactClicked })
    }

    @Test
    fun talkBackOffersPhoneActionsOnTheContactOnlyWhenItHasANumber() {
        show(SearchPreviewData.contactsAndShortcuts)
        val contact = composeRule.onNodeWithText("Petr Novák").fetchSemanticsNode()
        val actions = contact.config[SemanticsActions.CustomActions]
        assertEquals(listOf("Call", "Message"), actions.map { it.label })
        val other = composeRule.onNodeWithText("Petra Nováková").fetchSemanticsNode()
        assertFalse(other.config.contains(SemanticsActions.CustomActions))

        composeRule.runOnIdle { actions.forEach { assertTrue(it.action()) } }
        val clicks = events.filterIsInstance<SearchEvent.ChipClicked>()
        assertEquals(listOf("typed:Call", "typed:Message"), clicks.map { it.chip.key })
    }

    @Test
    fun theSettingsRowOpensSettingsAndCarriesTheEnterMarkAsBestMatch() {
        show(SearchPreviewData.launcherSettings)
        composeRule.onAllNodesWithContentDescription("Best match. Press Enter to open.", useUnmergedTree = true)
            .assertCountEquals(1)
        composeRule.onNodeWithText("DastLauncher settings").assertIsDisplayed().performClick()

        val click = events.filterIsInstance<SearchEvent.SettingsClicked>().single()
        assertEquals("DastLauncher settings", click.settings.label)
    }

    @Test
    fun aWebChipRunsWhenTapped() {
        show(SearchPreviewData.noResults)
        composeRule.onNodeWithText("DuckDuckGo").performClick()

        val click = events.filterIsInstance<SearchEvent.ChipClicked>().single()
        assertTrue(click.chip is ActionChip.Web)
    }

    @Test
    fun noWebChipsLeavesTheActionRowHidden() {
        show(SearchPreviewData.noResults.copy(chips = emptyList()))

        composeRule.onNodeWithText("DuckDuckGo").assertDoesNotExist()
    }

    @Test
    fun aPhoneNumberWithoutMatchesDoesNotPromiseAWebSearch() {
        show(SearchPreviewData.phoneNumber)

        composeRule.onNodeWithText(context.getString(R.string.search_chip_call)).assertExists()
        composeRule.onNodeWithText(context.getString(R.string.search_no_results_hint)).assertDoesNotExist()
    }

    @Test
    fun anEmptyFilteredListStillOffersAll() {
        show(
            SearchPreviewData.noResults.copy(
                filters = listOf(SearchSource.Apps, SearchSource.Contacts),
                selectedFilter = SearchSource.Contacts,
                bestMatchKey = null,
            ),
        )

        composeRule.onNodeWithText(context.getString(R.string.search_no_results_hint)).assertDoesNotExist()
        composeRule.onNodeWithText(context.getString(R.string.search_filter_all)).performClick()
        assertTrue(SearchEvent.FilterSelected(null) in events)
    }

    @Test
    fun theNoResultsLineIsAPoliteLiveRegionWithoutTheHint() {
        show(SearchPreviewData.noResults)

        val line = composeRule.onNodeWithText(context.getString(R.string.search_no_results, "zzqx"))
            .fetchSemanticsNode()
        assertEquals(LiveRegionMode.Polite, line.config[SemanticsProperties.LiveRegion])

        val hint = composeRule.onNodeWithText(context.getString(R.string.search_no_results_hint))
            .fetchSemanticsNode()
        assertFalse(hint.config.contains(SemanticsProperties.LiveRegion))
    }

    @Test
    fun thePermissionCardOffersAllowAndTurnOff() {
        show(SearchPreviewData.permissionBanner)
        composeRule.onNodeWithText("Allow").assertIsDisplayed().performClick()
        composeRule.onNodeWithText("Turn off").performClick()

        assertTrue(events.any { it is SearchEvent.BannerConfirmed })
        assertTrue(events.any { it is SearchEvent.BannerDismissed })
    }

    @Test
    fun showAllSelectsTheFilterOfItsBlock() {
        show(SearchPreviewData.results)
        composeRule.onNodeWithText("Show all (3)").performClick()

        assertTrue(SearchEvent.FilterSelected(SearchSource.Apps) in events)
    }

    @Test
    fun aNewBestMatchArrivingAfterItsTextIsScrolledIntoView() {
        val before = appResults("ca", listOf("Calendar") + filler())
        val after = appResults("ca", listOf("Camera", "Calendar") + filler())
        var state by mutableStateOf(before)
        composeRule.setContent {
            SearchPreviewTheme { SearchScreen(state = state, onEvent = {}, imeVisible = true) }
        }
        composeRule.waitForIdle()

        state = after
        composeRule.waitForIdle()

        composeRule.onNodeWithText("Camera").assertIsDisplayed()
    }

    @Test
    fun withTheKeyboardUpAtLargeFontThePermissionCardKeepsOnlyItsTitleAndActions() {
        composeRule.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale = 2f)) {
                SearchPreviewTheme {
                    SearchScreen(state = SearchPreviewData.keyboardResults, onEvent = {}, imeVisible = true)
                }
            }
        }
        val reason = "Allow access to your contacts to search by name or number."

        composeRule.onNodeWithText(reason).assertDoesNotExist()
        composeRule.onNodeWithContentDescription("Contacts. $reason").assertExists()
        composeRule.onNodeWithText("Allow").assertExists()
        composeRule.onNodeWithText("Camera").assertIsDisplayed()
    }

    @Test
    fun withTheKeyboardClosedThePermissionCardKeepsItsReason() {
        composeRule.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale = 2f)) {
                SearchPreviewTheme {
                    SearchScreen(state = SearchPreviewData.keyboardResults, onEvent = {}, imeVisible = false)
                }
            }
        }

        composeRule.onNodeWithText("Allow access to your contacts to search by name or number.").assertExists()
    }

    @Test
    fun resultsReplaceTheLoadingLineAndTheChipsAtOnce() {
        val loading = SearchUiState(
            text = "ma",
            body = SearchBody.Results(blocks = emptyList(), appsLoading = true),
            chips = listOf(SearchPreviewData.duckDuckGo),
        )
        var state by mutableStateOf(loading)
        composeRule.setContent {
            SearchPreviewTheme { SearchScreen(state = state, onEvent = {}) }
        }
        composeRule.onNodeWithText(context.getString(R.string.search_loading_apps)).assertIsDisplayed()
        composeRule.onNodeWithText("DuckDuckGo").assertIsDisplayed()

        composeRule.mainClock.autoAdvance = false
        Snapshot.withMutableSnapshot { state = SearchPreviewData.results.copy(chips = emptyList()) }
        composeRule.mainClock.advanceTimeByFrame()
        composeRule.mainClock.advanceTimeByFrame()
        composeRule.onNodeWithText(context.getString(R.string.search_loading_apps)).assertDoesNotExist()
        composeRule.onNodeWithText("Mail").assertIsDisplayed()
        composeRule.onNodeWithText("DuckDuckGo").assertDoesNotExist()
    }

    @Test
    fun theFirstResultsAndTheIdleViewAreNeverDrawnOverEachOther() {
        val idle = SearchPreviewData.recentlyInstalled
        val results = appResults("m", listOf("Mail"))
        var state by mutableStateOf(idle)
        composeRule.setContent {
            SearchPreviewTheme { SearchScreen(state = state, onEvent = {}) }
        }
        val heading = context.getString(R.string.search_recently_installed_heading)
        composeRule.onNodeWithText(heading).assertIsDisplayed()

        composeRule.mainClock.autoAdvance = false
        Snapshot.withMutableSnapshot { state = results }
        composeRule.mainClock.advanceTimeByFrame()
        composeRule.onNodeWithText("Mail").assertIsDisplayed()
        composeRule.onNodeWithText(heading).assertDoesNotExist()

        Snapshot.withMutableSnapshot { state = idle }
        composeRule.mainClock.advanceTimeByFrame()
        composeRule.onNodeWithText(heading).assertIsDisplayed()
        composeRule.onNodeWithText("Mail").assertDoesNotExist()
    }

    private fun filler() = (1..FILLER_ROWS).map { "Cafe $it" }

    private fun appResults(text: String, labels: List<String>): SearchUiState {
        val rows = labels.map { label ->
            SearchRow.App(
                AppEntryId("test.${label.lowercase().replace(' ', '.')}", "Main", 0L),
                label,
                ProfileKind.Personal,
                Availability.Available,
            )
        }
        return SearchUiState(
            text = text,
            body = SearchBody.Results(listOf(SearchBlock.Rows(SearchSource.Apps, rows))),
            chips = listOf(SearchPreviewData.duckDuckGo),
            bestMatchKey = rows.first().key,
            filters = listOf(SearchSource.Apps),
        )
    }

    private companion object {
        const val FILLER_ROWS = 20
    }

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun anArrowGoesFromTheFieldToTheNearestResultAndEnterOpensIt() {
        show(SearchPreviewData.suggestions)
        focusTheField()

        composeRule.onRoot().performKeyInput {
            pressKey(Key.DirectionUp)
            pressKey(Key.Enter)
        }
        composeRule.waitForIdle()

        assertEquals(1, events.count { it is SearchEvent.AppClicked })
    }

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun typingOnAResultGoesBackToTheField() {
        show(SearchPreviewData.suggestions)
        focusTheField()
        composeRule.onNode(hasSetTextAction()).performTextInput("c")

        composeRule.onRoot().performKeyInput {
            pressKey(Key.DirectionUp)
            pressKey(Key.A)
        }
        composeRule.waitForIdle()

        composeRule.onNode(hasSetTextAction()).assertIsFocused()
        assertEquals(SearchEvent.TextChanged("ca"), events.last { it is SearchEvent.TextChanged })
    }

    private fun focusTheField() {
        composeRule.runOnUiThread { inputMode?.requestInputMode(InputMode.Keyboard) }
        composeRule.onNode(hasSetTextAction()).requestFocus()
        composeRule.onNode(hasSetTextAction()).assertIsFocused()
    }
}
