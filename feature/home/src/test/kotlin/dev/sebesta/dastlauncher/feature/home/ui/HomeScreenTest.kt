package dev.sebesta.dastlauncher.feature.home.ui

import android.content.Context
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.feature.home.HomeEvent
import dev.sebesta.dastlauncher.feature.home.HomeScreen
import dev.sebesta.dastlauncher.feature.home.HomeUiState
import dev.sebesta.dastlauncher.feature.home.R
import dev.sebesta.dastlauncher.feature.home.data.HomePreferences
import dev.sebesta.dastlauncher.feature.home.data.PreviewData
import dev.sebesta.dastlauncher.feature.home.data.ThumbSide
import dev.sebesta.dastlauncher.feature.home.list.ListLayerState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h720dp-xxhdpi")
class HomeScreenTest {
    @get:Rule
    val compose = createComposeRule()

    private val events = mutableListOf<HomeEvent>()
    private val context: Context = ApplicationProvider.getApplicationContext()

    private fun string(id: Int, vararg args: Any) = context.getString(id, *args)

    private fun ready(
        layer: ListLayerState = ListLayerState.Home,
        thumbSide: ThumbSide = ThumbSide.Right,
    ) = HomeUiState.Ready(
        favourites = PreviewData.favourites,
        sections = PreviewData.sections,
        layer = layer,
        preferences = HomePreferences(thumbSide = thumbSide),
    )

    private fun show(state: HomeUiState) {
        compose.setContent { DastLauncherTheme { HomeScreen(state, onEvent = { events += it }) } }
    }

    private fun rail() = compose.onNodeWithContentDescription(string(R.string.home_rail_name))

    @Test
    fun theRailIsASliderOverTheHomeEntryAndEverySection() {
        show(ready())

        val info = rail().fetchSemanticsNode().config[SemanticsProperties.ProgressBarRangeInfo]
        assertEquals(0f, info.current)
        assertEquals(PreviewData.sections.size.toFloat(), info.range.endInclusive)
    }

    @Test
    fun theRailReportsTheHomeEntryWhileTheHomeLayerIsShown() {
        show(ready())

        val description = rail().fetchSemanticsNode().config[SemanticsProperties.StateDescription]
        val expected = string(
            R.string.home_rail_state,
            string(R.string.home_rail_home),
            1,
            PreviewData.sections.size + 1,
        )
        assertEquals(expected, description)
    }

    @Test
    fun theRailReportsTheShownSection() {
        show(ready(layer = ListLayerState.Parked(section = 1)))

        val info = rail().fetchSemanticsNode().config[SemanticsProperties.ProgressBarRangeInfo]
        assertEquals(2f, info.current)
    }

    @Test
    fun settingProgressJumpsToThatEntry() {
        show(ready())

        rail().performSemanticsAction(SemanticsActions.SetProgress) { it(3f) }

        assertEquals(listOf(HomeEvent.RailSelected(3), HomeEvent.RailReleased(3)), events)
    }

    @Test
    fun theRailOffersJumpActionsWithNamesForScreenReaders() {
        show(ready(layer = ListLayerState.Parked(section = 1)))

        val labels = rail().fetchSemanticsNode().config[SemanticsActions.CustomActions].map { it.label }
        assertTrue(string(R.string.home_rail_action_next) in labels)
        assertTrue(string(R.string.home_rail_action_previous) in labels)
        assertTrue(string(R.string.home_rail_action_first) in labels)
        assertTrue(string(R.string.home_rail_action_last) in labels)
        assertTrue(string(R.string.home_rail_action_home) in labels)
    }

    @Test
    fun theNextActionMovesOneSectionDown() {
        show(ready(layer = ListLayerState.Parked(section = 1)))
        val next = rail().fetchSemanticsNode().config[SemanticsActions.CustomActions]
            .first { it.label == string(R.string.home_rail_action_next) }

        compose.runOnUiThread { next.action() }

        assertEquals(listOf(HomeEvent.RailSelected(3), HomeEvent.RailReleased(3)), events)
    }

    @Test
    fun theRailSitsFlushToTheThumbSide() {
        show(ready(thumbSide = ThumbSide.Right))
        val right = rail().fetchSemanticsNode().boundsInRoot
        val windowWidth = compose.onRoot().fetchSemanticsNode().boundsInRoot.width

        assertEquals(windowWidth, right.right, 1f)
    }

    @Test
    fun mirroringPutsTheRailOnTheLeftEdge() {
        show(ready(thumbSide = ThumbSide.Left))

        assertEquals(0f, rail().fetchSemanticsNode().boundsInRoot.left, 1f)
    }

    @Test
    fun favouritesAreShownOnTheHomeLayerAndTheListIsNot() {
        show(ready())

        compose.onNodeWithText("Phone").assertIsDisplayed()
        compose.onAllNodesWithText("Zprávy").assertCountEquals(0)
    }

    @Test
    fun sectionHeadingsAreHeadings() {
        show(ready(layer = ListLayerState.Parked(section = 0)))

        val headings = compose.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading))
            .fetchSemanticsNodes()
        assertTrue(headings.isNotEmpty())
    }

    @Test
    fun touchingTheRailOpensTheListAtOnceWithoutWaitingForALift() {
        show(ready())
        val strip = rail().fetchSemanticsNode().boundsInRoot

        compose.onRoot().performTouchInput { down(Offset(strip.center.x, strip.top + strip.height / 4f)) }
        compose.waitForIdle()

        assertTrue(events.any { it is HomeEvent.RailSelected })
        assertTrue(events.none { it is HomeEvent.RailReleased })

        compose.onRoot().performTouchInput { up() }
        compose.waitForIdle()

        assertTrue(events.any { it is HomeEvent.RailReleased })
    }

    @Test
    fun aRowCanBeOpenedAndOffersAnAppOptionsAction() {
        show(ready())
        val phone = PreviewData.favourites.first { it.label == "Phone" }

        compose.onNodeWithText("Phone").performClick()
        val row = compose.onNodeWithText("Phone", useUnmergedTree = false).fetchSemanticsNode()
        val options = string(R.string.home_app_action_options)
        val action = row.config[SemanticsActions.CustomActions].first { it.label == options }
        compose.runOnUiThread { action.action() }

        assertTrue(events.any { it is HomeEvent.AppLaunchRequested && it.app == phone })
        assertTrue(events.any { it is HomeEvent.AppOptionsRequested && it.app == phone })
    }

    @Test
    fun theHomeLayerOffersAnOpenAppListAction() {
        show(ready())

        val labels = compose.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsActions.CustomActions))
            .fetchSemanticsNodes()
            .flatMap { it.config[SemanticsActions.CustomActions] }
            .map { it.label }
        assertTrue(string(R.string.home_action_open_app_list) in labels)
    }

    @Test
    fun loadingShowsAnAnnouncedProgressIndicator() {
        show(HomeUiState.Loading)

        compose.onNodeWithContentDescription(string(R.string.home_loading)).assertIsDisplayed()
    }

    @Test
    fun aFailureOffersRetry() {
        show(HomeUiState.Failed)

        compose.onNodeWithText(string(R.string.home_error_retry)).performClick()

        assertEquals(listOf<HomeEvent>(HomeEvent.RetryRequested), events)
    }
}
