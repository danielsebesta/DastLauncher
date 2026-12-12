package dev.sebesta.dastlauncher.feature.home.ui

import android.content.Context
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppSection
import dev.sebesta.dastlauncher.core.model.PrivateSpace
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.feature.home.AppOptions
import dev.sebesta.dastlauncher.feature.home.HomeEvent
import dev.sebesta.dastlauncher.feature.home.HomeScreen
import dev.sebesta.dastlauncher.feature.home.HomeUiState
import dev.sebesta.dastlauncher.feature.home.R
import dev.sebesta.dastlauncher.feature.home.WorkApps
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

    private fun swipeRow(label: String, dxPx: Float) {
        compose.onNodeWithText(label).performTouchInput {
            down(center)
            moveBy(Offset(dxPx / 2, 0f))
            moveBy(Offset(dxPx / 2, 0f))
            up()
        }
        compose.waitForIdle()
    }

    private fun optionsRequested(label: String) =
        events.any { it is HomeEvent.AppOptionsRequested && it.app.label == label }

    @Test
    fun swipingARowTowardTheThumbEdgePastTheArmDistanceOpensItsSheet() {
        show(ready(thumbSide = ThumbSide.Right))

        // 72 dp at 3 px per dp is 216 px; the slop comes on top.
        swipeRow("Phone", dxPx = 300f)

        assertTrue(optionsRequested("Phone"))
        assertTrue(events.none { it is HomeEvent.AppLaunchRequested })
    }

    @Test
    fun aShortSwipeTowardTheThumbEdgeSpringsBackAndAsksForNothing() {
        show(ready(thumbSide = ThumbSide.Right))

        swipeRow("Phone", dxPx = 120f)

        assertTrue(events.isEmpty())
    }

    @Test
    fun swipingARowTowardTheMiddleAsksForNothing() {
        show(ready(thumbSide = ThumbSide.Right))

        swipeRow("Phone", dxPx = -300f)

        assertEquals(emptyList<HomeEvent>(), events)
    }

    @Test
    fun withTheThumbOnTheLeftTheSheetOpensOnALeftwardSwipe() {
        show(ready(thumbSide = ThumbSide.Left))

        swipeRow("Phone", dxPx = 300f)
        assertTrue(events.isEmpty())

        swipeRow("Phone", dxPx = -300f)
        assertTrue(optionsRequested("Phone"))
    }

    private fun swipeEmptySpace(dyPx: Float) {
        compose.onRoot().performTouchInput {
            down(Offset(300f, 700f))
            moveBy(Offset(0f, dyPx / 2))
            moveBy(Offset(0f, dyPx / 2))
            up()
        }
        compose.waitForIdle()
    }

    @Test
    fun swipingUpOnEmptySpacePastTheArmDistanceAsksForSearch() {
        show(ready())

        swipeEmptySpace(dyPx = -400f)

        assertEquals(listOf<HomeEvent>(HomeEvent.OpenSearchRequested), events)
    }

    @Test
    fun aShortSwipeUpOnEmptySpaceAsksForNothing() {
        show(ready())

        swipeEmptySpace(dyPx = -150f)

        assertTrue(events.isEmpty())
    }

    @Test
    fun swipingDownOnEmptySpaceAsksForNothing() {
        show(ready())

        swipeEmptySpace(dyPx = 400f)

        assertTrue(events.isEmpty())
    }

    @Test
    fun withTheListOpenASwipeUpDoesNotAskForSearch() {
        show(ready(layer = ListLayerState.Parked(section = 0)))

        swipeEmptySpace(dyPx = -400f)

        assertTrue(events.none { it == HomeEvent.OpenSearchRequested })
    }

    @Test
    fun theSearchButtonAsksForSearchWithoutAGesture() {
        show(ready())

        compose.onNodeWithContentDescription(string(R.string.home_action_search)).performClick()

        assertEquals(listOf<HomeEvent>(HomeEvent.OpenSearchRequested), events)
    }

    @Test
    fun theSearchButtonIsAtTheEdgeAwayFromTheThumb() {
        show(ready(thumbSide = ThumbSide.Right))
        val button = compose.onNodeWithContentDescription(string(R.string.home_action_search))
        val windowWidth = compose.onRoot().fetchSemanticsNode().boundsInRoot.width

        assertTrue(button.fetchSemanticsNode().boundsInRoot.center.x < windowWidth / 2)
    }

    @Test
    fun theSearchButtonMirrorsWithTheThumbSide() {
        show(ready(thumbSide = ThumbSide.Left))
        val button = compose.onNodeWithContentDescription(string(R.string.home_action_search))
        val windowWidth = compose.onRoot().fetchSemanticsNode().boundsInRoot.width

        assertTrue(button.fetchSemanticsNode().boundsInRoot.center.x > windowWidth / 2)
    }

    @Test
    fun theSearchButtonIsHiddenWhileTheListIsOpen() {
        show(ready(layer = ListLayerState.Parked(section = 0)))

        compose.onAllNodesWithContentDescription(string(R.string.home_action_search)).assertCountEquals(0)
    }

    @Test
    fun theHomeLayerOffersASearchAction() {
        show(ready())

        val action = compose.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsActions.CustomActions))
            .fetchSemanticsNodes()
            .flatMap { it.config[SemanticsActions.CustomActions] }
            .first { it.label == string(R.string.home_action_search) }
        compose.runOnUiThread { action.action() }

        assertEquals(listOf<HomeEvent>(HomeEvent.OpenSearchRequested), events)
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
    fun loadingSaysSo() {
        show(HomeUiState.Loading)

        compose.onNodeWithText(string(R.string.home_loading)).assertIsDisplayed()
    }

    @Test
    fun unavailableOffersRetry() {
        show(HomeUiState.Unavailable)

        compose.onNodeWithText(string(R.string.home_error_title)).assertIsDisplayed()

        compose.onNodeWithText(string(R.string.home_error_retry)).performClick()

        assertEquals(listOf<HomeEvent>(HomeEvent.RetryRequested), events)
    }

    private fun listOnly(
        entries: List<AppEntry> = PreviewData.sections.first().entries,
        workApps: WorkApps? = null,
        privateSpace: PrivateSpace? = null,
    ) = ready(layer = ListLayerState.Parked(section = 0)).copy(
        sections = listOf(AppSection("A", entries)),
        workApps = workApps,
        privateSpace = privateSpace,
    )

    @Test
    fun aPausedWorkAppIsReadAsWorkAndPaused() {
        val teams = PreviewData.entry("Teams", "T", ProfileKind.Work, PreviewData.WORK_SERIAL)
            .copy(isProfilePaused = true)
        show(listOnly(entries = listOf(teams)))

        val row = compose.onNodeWithText("Teams", useUnmergedTree = false).fetchSemanticsNode()
        val expected = "${string(R.string.home_profile_work)}, ${string(R.string.home_tag_paused)}"
        assertEquals(expected, row.config[SemanticsProperties.StateDescription])
    }

    @Test
    fun aPlainPersonalAppHasNoStateDescription() {
        show(listOnly())

        val row = compose.onNodeWithText("Alarm", useUnmergedTree = false).fetchSemanticsNode()
        assertTrue(SemanticsProperties.StateDescription !in row.config)
    }

    @Test
    fun theWorkRowSwitchAsksForPausedWhenItIsOn() {
        show(listOnly(workApps = WorkApps(isPaused = false, canPause = true)))

        compose.onNodeWithText(string(R.string.home_work_apps_title)).performClick()

        assertEquals(listOf<HomeEvent>(HomeEvent.WorkAppsPausedChanged(paused = true)), events)
    }

    @Test
    fun theWorkRowSwitchIsDisabledWithAnExplanationWithoutTheHomeRole() {
        show(listOnly(workApps = WorkApps(isPaused = false, canPause = false)))

        compose.onNodeWithText(string(R.string.home_work_apps_needs_home_app)).assertExists()
        compose.onNodeWithText(string(R.string.home_work_apps_title)).performClick()

        assertTrue(events.isEmpty())
    }

    @Test
    fun aLockedPrivateSpaceShowsOnlyItsHeaderWithUnlock() {
        val locked =
            PrivateSpace(PreviewData.PRIVATE_SERIAL, isLocked = true, isHiddenWhenLocked = null, entries = emptyList())
        show(listOnly(privateSpace = locked))

        compose.onNodeWithText(string(R.string.home_private_title)).assertExists()
        compose.onNodeWithText(string(R.string.home_private_unlock)).performClick()

        assertEquals(listOf<HomeEvent>(HomeEvent.PrivateSpaceLockChanged(locked = false)), events)
    }

    @Test
    fun anUnlockedPrivateSpaceListsItsAppsUnderTheHeaderWithLock() {
        val vault = PreviewData.entry("Vault", "V", ProfileKind.Private, PreviewData.PRIVATE_SERIAL)
        val unlocked =
            PrivateSpace(
                PreviewData.PRIVATE_SERIAL,
                isLocked = false,
                isHiddenWhenLocked = null,
                entries = listOf(vault),
            )
        show(listOnly(privateSpace = unlocked))

        compose.onNodeWithText("Vault").assertExists()
        compose.onNodeWithText(string(R.string.home_private_lock)).performClick()

        assertEquals(listOf<HomeEvent>(HomeEvent.PrivateSpaceLockChanged(locked = true)), events)
    }

    @Test
    fun noPrivateSpaceMeansNothingAboutItIsShown() {
        show(listOnly())

        compose.onAllNodesWithText(string(R.string.home_private_title)).assertCountEquals(0)
    }

    @Test
    fun thePausedPromptOffersTurnOnAndCancel() {
        val teams = PreviewData.entry("Teams", "T", ProfileKind.Work, PreviewData.WORK_SERIAL)
        show(ready().copy(pausedPrompt = teams))

        compose.onNodeWithText(string(R.string.home_paused_title)).assertIsDisplayed()
        compose.onNodeWithText(string(R.string.home_paused_turn_on)).performClick()
        compose.onNodeWithText(string(R.string.home_paused_cancel)).performClick()

        assertEquals(listOf(HomeEvent.PausedPromptConfirmed, HomeEvent.PausedPromptDismissed), events)
    }

    @Test
    fun theNotHomeCardOffersSetAsHomeAndNotNow() {
        show(ready().copy(showNotHomeCard = true))

        compose.onNodeWithText(string(R.string.home_not_home_message)).assertIsDisplayed()
        compose.onNodeWithText(string(R.string.home_not_home_set)).performClick()
        compose.onNodeWithText(string(R.string.home_not_home_not_now)).performClick()

        assertEquals(listOf(HomeEvent.SetAsHomeRequested, HomeEvent.NotHomeCardDismissed), events)
    }

    @Test
    fun noCardIsShownWhileTheRoleIsHeld() {
        show(ready())

        compose.onAllNodesWithText(string(R.string.home_not_home_message)).assertCountEquals(0)
    }

    @Test
    fun theOptionsSheetOffersNoFavouriteActionForAPrivateApp() {
        val vault = PreviewData.entry("Vault", "V", ProfileKind.Private, PreviewData.PRIVATE_SERIAL)
        show(ready().copy(optionsFor = AppOptions(vault, isFavourite = false, canFavourite = false)))

        compose.onNodeWithText(string(R.string.home_options_app_info)).assertExists()
        compose.onAllNodesWithText(string(R.string.home_options_add_favourite)).assertCountEquals(0)
    }
}
