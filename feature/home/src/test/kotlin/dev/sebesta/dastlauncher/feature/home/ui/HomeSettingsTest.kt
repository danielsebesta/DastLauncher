package dev.sebesta.dastlauncher.feature.home.ui

import android.content.Context
import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.feature.home.HomeEvent
import dev.sebesta.dastlauncher.feature.home.HomeScreen
import dev.sebesta.dastlauncher.feature.home.HomeUiState
import dev.sebesta.dastlauncher.feature.home.R
import dev.sebesta.dastlauncher.feature.home.data.HomePreferences
import dev.sebesta.dastlauncher.feature.home.data.PreviewData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * The home settings the settings screen writes: the Settings row and its accessibility action at the end of the app
 * list, the hidden rail, and hidden favourite labels (settings spec rules 13, 37 and 39).
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h720dp-xxhdpi")
class HomeSettingsTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val events = mutableListOf<HomeEvent>()
    private val context: Context = ApplicationProvider.getApplicationContext()

    private fun string(id: Int, vararg args: Any) = context.getString(id, *args)

    private fun ready(thumbSide: ThumbSide = ThumbSide.Right, preferences: HomePreferences? = null) =
        HomeUiState.Ready(
            favouriteItems = PreviewData.favouriteItems,
            sections = PreviewData.homeSections,
            preferences = preferences ?: HomePreferences(thumbSide = thumbSide),
        )

    // The Home-press settle signals ride the same event stream but are not user actions; these tests assert the
    // actions, and the settle itself is covered by HomePressDeciderTest.
    private fun record(event: HomeEvent) {
        val settleSignal = event is HomeEvent.TouchEnded || event is HomeEvent.ColumnAtRestChanged ||
            event is HomeEvent.AppListOpenChanged
        if (!settleSignal) events += event
    }

    private fun show(state: HomeUiState, header: @Composable () -> Unit = {}) {
        compose.setContent { DastLauncherTheme { HomeScreen(state, onEvent = ::record, header = header) } }
    }

    private fun headingNodes(section: String) = compose
        .onAllNodesWithContentDescription(string(R.string.home_section_heading, section))
        .fetchSemanticsNodes()

    private fun rail() = compose.onNodeWithContentDescription(string(R.string.home_rail_name))

    private fun setRailProgress(entry: Float) {
        rail().performSemanticsAction(SemanticsActions.SetProgress) { it(entry) }
        compose.waitForIdle()
    }

    @Test
    fun theColumnOffersASettingsAction() {
        show(ready())

        val action = compose.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsActions.CustomActions))
            .fetchSemanticsNodes()
            .flatMap { it.config[SemanticsActions.CustomActions] }
            .first { it.label == string(R.string.home_settings_row) }
        compose.runOnUiThread { action.action() }

        assertEquals(listOf<HomeEvent>(HomeEvent.OpenSettingsRequested), events)
    }

    @Test
    fun theEndOfTheAppListHoldsTheSettingsRow() {
        show(ready())

        // At rest the list is not in the column; touching the rail opens it (design brief section 1).
        setRailProgress(3f)
        assertTrue(headingNodes("C").isNotEmpty())

        // The preview apps include one named "Settings", so the terminal row is the last node with that text.
        val list = compose.onNode(hasScrollAction())
        val lastIndex = list.fetchSemanticsNode().config[SemanticsProperties.CollectionInfo].rowCount - 1
        list.performSemanticsAction(SemanticsActions.ScrollToIndex) { it(lastIndex) }
        compose.waitForIdle()
        compose.onAllNodesWithText(string(R.string.home_settings_row)).onLast().assertIsDisplayed().performClick()

        assertEquals(listOf<HomeEvent>(HomeEvent.OpenSettingsRequested), events)
    }

    @Test
    fun jumpingToTheSettingsRailEntryLandsOnTheSettingsSection() {
        show(ready())

        val settingsEntry = PreviewData.sections.size + 1f
        setRailProgress(settingsEntry)

        val progress = rail().fetchSemanticsNode().config[SemanticsProperties.ProgressBarRangeInfo].current
        assertEquals(settingsEntry, progress)
        compose.onAllNodesWithText(string(R.string.home_settings_row)).onLast().assertIsDisplayed()
    }

    @Test
    fun aHiddenRailLeavesNoRailOnHome() {
        show(ready(preferences = HomePreferences(showRail = false)))

        compose.onAllNodesWithContentDescription(string(R.string.home_rail_name)).assertCountEquals(0)
    }

    @Test
    fun aHiddenRailLeavesTheAppListReachableByTheOpenAppListAction() {
        show(ready(preferences = HomePreferences(showRail = false)))

        val labels = compose.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsActions.CustomActions))
            .fetchSemanticsNodes()
            .flatMap { it.config[SemanticsActions.CustomActions] }
            .map { it.label }
        assertTrue(string(R.string.home_action_open_app_list) in labels)
    }

    @Test
    fun hiddenFavouriteLabelsLeaveTheIconAndTheNameForScreenReaders() {
        var preferences by mutableStateOf(HomePreferences())
        compose.setContent {
            DastLauncherTheme { HomeScreen(ready(preferences = preferences), onEvent = { events += it }) }
        }
        val withLabels = compose.onAllNodesWithText("Phone").fetchSemanticsNodes().size

        preferences = HomePreferences(showFavouriteLabels = false)
        compose.waitForIdle()

        assertEquals(withLabels - 1, compose.onAllNodesWithText("Phone").fetchSemanticsNodes().size)
        compose.onNodeWithContentDescription("Phone").assertIsDisplayed()
    }
}
