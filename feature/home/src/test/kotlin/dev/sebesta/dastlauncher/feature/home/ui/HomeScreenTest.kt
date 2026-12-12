package dev.sebesta.dastlauncher.feature.home.ui

import android.content.Context
import androidx.activity.ComponentActivity
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppSection
import dev.sebesta.dastlauncher.core.model.PrivateSpace
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.feature.home.HomeEvent
import dev.sebesta.dastlauncher.feature.home.HomeScreen
import dev.sebesta.dastlauncher.feature.home.HomeUiState
import dev.sebesta.dastlauncher.feature.home.R
import dev.sebesta.dastlauncher.feature.home.WorkApps
import dev.sebesta.dastlauncher.feature.home.data.HomePreferences
import dev.sebesta.dastlauncher.feature.home.data.PreviewData
import dev.sebesta.dastlauncher.feature.home.data.ThumbSide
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
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val events = mutableListOf<HomeEvent>()
    private val context: Context = ApplicationProvider.getApplicationContext()

    private fun string(id: Int, vararg args: Any) = context.getString(id, *args)

    private fun ready(thumbSide: ThumbSide = ThumbSide.Right) = HomeUiState.Ready(
        favouriteItems = PreviewData.favouriteItems,
        sections = PreviewData.sections,
        preferences = HomePreferences(thumbSide = thumbSide),
    )

    // The Home-press settle signals ride the same event stream but are not user actions; these tests assert the
    // actions, and the settle itself is covered by HomePressDeciderTest.
    private fun record(event: HomeEvent) {
        if (event !is HomeEvent.TouchEnded && event !is HomeEvent.ColumnAtRestChanged) events += event
    }

    private fun show(state: HomeUiState, header: @Composable () -> Unit = {}) {
        compose.setContent { DastLauncherTheme { HomeScreen(state, onEvent = ::record, header = header) } }
    }

    private fun headingNodes(section: String) = compose
        .onAllNodesWithContentDescription(string(R.string.home_section_heading, section))
        .fetchSemanticsNodes()

    private fun rail() = compose.onNodeWithContentDescription(string(R.string.home_rail_name))

    private fun railProgress() = rail().fetchSemanticsNode().config[SemanticsProperties.ProgressBarRangeInfo].current

    private fun setRailProgress(entry: Float) {
        rail().performSemanticsAction(SemanticsActions.SetProgress) { it(entry) }
        compose.waitForIdle()
    }

    private fun headingTop(section: String) = compose
        .onNodeWithContentDescription(string(R.string.home_section_heading, section))
        .fetchSemanticsNode().boundsInRoot.top

    private fun firstFavouriteScrolledAway() = compose.onAllNodesWithText("Phone").fetchSemanticsNodes()
        .firstOrNull()?.let { it.boundsInRoot.top < topLine } ?: true

    private fun rowTop(label: String) = compose.onNodeWithText(label).fetchSemanticsNode().boundsInRoot.top

    /** 45 % of the 2160 px window, the column's top line. */
    private val topLine = 972f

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
            string(R.string.home_rail_favourites),
            1,
            PreviewData.sections.size + 1,
        )
        assertEquals(expected, description)
    }

    @Test
    fun theRailReportsTheSectionTheColumnWasMovedTo() {
        show(ready())

        setRailProgress(2f)

        assertEquals(2f, railProgress())
    }

    @Test
    fun settingProgressMovesTheColumnSoTheSectionHeadingSitsOnTheTopLine() {
        show(ready())

        setRailProgress(3f)

        assertEquals(topLine, headingTop("C"), 1f)
    }

    @Test
    fun settingProgressToTheHomeEntryBringsTheFavouritesBackToTheTopLine() {
        show(ready())
        setRailProgress(3f)

        setRailProgress(0f)

        assertEquals(topLine, rowTop("Phone"), 1f)
        assertEquals(0f, railProgress())
    }

    @Test
    fun theRailOffersJumpActionsWithNamesForScreenReaders() {
        show(ready())

        val labels = rail().fetchSemanticsNode().config[SemanticsActions.CustomActions].map { it.label }
        assertTrue(string(R.string.home_rail_action_next) in labels)
        assertTrue(string(R.string.home_rail_action_previous) in labels)
        assertTrue(string(R.string.home_rail_action_first) in labels)
        assertTrue(string(R.string.home_rail_action_last) in labels)
        assertTrue(string(R.string.home_rail_action_home) in labels)
    }

    @Test
    fun theNextActionMovesOneSectionDown() {
        show(ready())
        setRailProgress(2f)
        val next = rail().fetchSemanticsNode().config[SemanticsActions.CustomActions]
            .first { it.label == string(R.string.home_rail_action_next) }

        compose.runOnUiThread { next.action() }
        compose.waitForIdle()

        assertEquals(3f, railProgress())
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
    fun theFirstFavouriteSitsOnTheTopLineAtRest() {
        show(ready())

        assertEquals(topLine, rowTop("Phone"), 1f)
    }

    @Test
    fun theListIsBelowTheBottomEdgeAtRestSoNothingPeeksUnderTheFavourites() {
        show(ready())
        val windowHeight = compose.onRoot().fetchSemanticsNode().boundsInRoot.height

        assertTrue(headingNodes("A").all { it.boundsInRoot.top >= windowHeight })
        assertTrue(
            compose.onAllNodesWithText("Alarm").fetchSemanticsNodes().all {
                it.boundsInRoot.top >= windowHeight
            },
        )
    }

    @Test
    fun withFewFavouritesTheListIsStillBelowTheBottomEdgeAtRest() {
        show(ready().copy(favouriteItems = PreviewData.favouriteItems.take(2)))
        val windowHeight = compose.onRoot().fetchSemanticsNode().boundsInRoot.height

        assertTrue(headingNodes("A").all { it.boundsInRoot.top >= windowHeight })
    }

    @Test
    fun rowsAreLeftAlignedWithTheSameStartMarginForBothThumbSides() {
        show(ready(ThumbSide.Right))
        assertEquals(24f * 3f, compose.onNodeWithText("Phone").fetchSemanticsNode().boundsInRoot.left, 1f)
    }

    @Test
    fun withTheRailOnTheLeftRowsStartAfterTheStripAndStayLeftAligned() {
        show(ready(ThumbSide.Left))

        assertEquals((48f + 8f) * 3f, compose.onNodeWithText("Phone").fetchSemanticsNode().boundsInRoot.left, 1f)
    }

    @Test
    fun theHeaderSitsDirectlyAboveTheFirstFavouriteAlignedWithTheRows() {
        show(ready(), header = { Text("Header", Modifier.testTag("header")) })
        val header = compose.onNodeWithTag("header").fetchSemanticsNode().boundsInRoot

        assertEquals(topLine - 8f * 3f, header.bottom, 2f)
        // The glance header pads its lines by 8 dp itself, which brings its text to the rows' edge.
        assertEquals((24f - 8f) * 3f, header.left, 1f)
    }

    @Test
    fun theHeaderAndTheFavouritesGoAwayWhileTheScrubbedSectionShows() {
        show(ready(), header = { Text("Header", Modifier.testTag("header")) })

        setRailProgress(3f)

        assertTrue(compose.onAllNodesWithText("Phone").fetchSemanticsNodes().isEmpty() || rowTop("Phone") < 0f)
        assertTrue(compose.onNodeWithTag("header").fetchSemanticsNode().boundsInRoot.bottom <= 0f)
        assertEquals(topLine, headingTop("C"), 1f)
    }

    @Test
    fun theAreaAboveTheTopLineShowsNoRow() {
        show(ready())

        val tops = compose.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsActions.CustomActions))
            .fetchSemanticsNodes()
            .filter { node ->
                node.config[SemanticsActions.CustomActions].any {
                    it.label ==
                        string(R.string.home_app_action_options)
                }
            }
            .map { it.boundsInRoot.top }
        assertTrue(tops.isNotEmpty())
        assertTrue(tops.all { it >= topLine })
    }

    @Test
    fun withNoFavouritesALineSaysSoAndTheListFollowsIt() {
        show(ready().copy(favouriteItems = emptyList()))

        compose.onNodeWithText(string(R.string.home_empty_favourites)).assertIsDisplayed()
        assertTrue(headingTop("A") > topLine)
    }

    @Test
    fun sectionHeadingsAreHeadings() {
        show(ready())
        setRailProgress(3f)

        val headings = compose.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading))
            .fetchSemanticsNodes()
        assertTrue(headings.isNotEmpty())
    }

    @Test
    fun touchingARailLetterMovesTheColumnBeforeTheFingerLiftsAndLiftingKeepsIt() {
        show(ready())
        val strip = rail().fetchSemanticsNode().boundsInRoot

        compose.onRoot().performTouchInput { down(Offset(strip.center.x, strip.top + strip.height / 2f)) }
        compose.waitForIdle()
        val shown = railProgress().toInt()

        assertTrue(shown > 0)
        val section = PreviewData.sections[shown - 1].label
        assertEquals(topLine, headingTop(section), 1f)

        compose.onRoot().performTouchInput { up() }
        compose.waitForIdle()

        assertEquals(topLine, headingTop(section), 1f)
    }

    @Test
    fun liftingOnTheHomeEntryLeavesTheColumnAtRest() {
        show(ready())
        setRailProgress(4f)
        val strip = rail().fetchSemanticsNode().boundsInRoot

        compose.onRoot().performTouchInput { down(Offset(strip.center.x, strip.top + 2f)) }
        compose.waitForIdle()
        compose.onRoot().performTouchInput { up() }
        compose.waitForIdle()

        assertEquals(topLine, rowTop("Phone"), 1f)
        assertEquals(0f, railProgress())
    }

    @Test
    fun scrollingTheColumnUpReachesTheListWithoutAnyLayerChange() {
        show(ready())

        compose.onNodeWithText("Phone").performTouchInput { swipeUp(startY = centerY, endY = centerY - 600f) }
        compose.waitForIdle()

        assertTrue(firstFavouriteScrolledAway())
    }

    @Test
    fun backReturnsAScrolledColumnToRestAndDoesNothingAtRest() {
        show(ready())
        compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
        compose.waitForIdle()
        assertEquals(topLine, rowTop("Phone"), 1f)

        setRailProgress(3f)
        compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
        compose.waitForIdle()

        assertEquals(topLine, rowTop("Phone"), 1f)
    }

    @Test
    fun theHomeRequestReturnsAScrolledColumnToRest() {
        var state by mutableStateOf<HomeUiState>(ready())
        compose.setContent { DastLauncherTheme { HomeScreen(state, onEvent = ::record) } }
        setRailProgress(3f)

        state = ready().copy(restRequests = 1)
        compose.waitForIdle()

        assertEquals(topLine, rowTop("Phone"), 1f)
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

    private fun rowPopupRequested(label: String) =
        events.any { it is HomeEvent.RowPopupRequested && it.app.label == label }

    @Test
    fun swipingARowTowardTheThumbEdgePastTheArmDistanceOpensItsRowPopup() {
        show(ready(thumbSide = ThumbSide.Right))

        // 72 dp at 3 px per dp is 216 px; the slop comes on top.
        swipeRow("Phone", dxPx = 300f)

        assertTrue(rowPopupRequested("Phone"))
        assertTrue(events.none { it is HomeEvent.AppLaunchRequested || it is HomeEvent.AppOptionsRequested })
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
    fun withTheThumbOnTheLeftTheRowPopupOpensOnALeftwardSwipe() {
        show(ready(thumbSide = ThumbSide.Left))

        swipeRow("Phone", dxPx = 300f)
        assertTrue(events.isEmpty())

        swipeRow("Phone", dxPx = -300f)
        assertTrue(rowPopupRequested("Phone"))
    }

    private fun swipeEmptySpace(dyPx: Float) {
        compose.onRoot().performTouchInput {
            down(Offset(300f, 300f))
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
    fun swipingDownOnEmptySpaceAtRestAsksForTheNotificationShade() {
        show(ready())

        swipeEmptySpace(dyPx = 400f)

        assertEquals(listOf<HomeEvent>(HomeEvent.NotificationShadeRequested), events)
    }

    @Test
    fun swipingUpOnARowScrollsTheColumnInsteadOfAskingForSearch() {
        show(ready())

        compose.onNodeWithText("Phone").performTouchInput { swipeUp(startY = centerY, endY = centerY - 400f) }
        compose.waitForIdle()

        assertTrue(events.none { it == HomeEvent.OpenSearchRequested })
        assertTrue(firstFavouriteScrolledAway())
    }

    @Test
    fun withTheColumnScrolledAwayASwipeUpInTheHeaderZoneDoesNotAskForSearch() {
        show(ready())
        setRailProgress(3f)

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
    fun theSearchButtonStaysInTheHeaderZoneWhileTheColumnIsScrolledAway() {
        show(ready())
        setRailProgress(3f)

        compose.onNodeWithContentDescription(string(R.string.home_action_search)).assertIsDisplayed()
    }

    @Test
    fun theColumnOffersASearchAction() {
        show(ready())

        val action = compose.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsActions.CustomActions))
            .fetchSemanticsNodes()
            .flatMap { it.config[SemanticsActions.CustomActions] }
            .first { it.label == string(R.string.home_action_search) }
        compose.runOnUiThread { action.action() }

        assertEquals(listOf<HomeEvent>(HomeEvent.OpenSearchRequested), events)
    }

    @Test
    fun theColumnOffersAnOpenAppListAction() {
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
    ) = ready().copy(
        favouriteItems = emptyList(),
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
    fun aSuspendedAppIsReadAsPausedAndStillOpens() {
        val frozen = PreviewData.entry("Frozen", "A").copy(isSuspended = true)
        show(listOnly(entries = listOf(frozen)))

        val row = compose.onNodeWithText("Frozen", useUnmergedTree = false).fetchSemanticsNode()
        assertEquals(string(R.string.home_tag_paused), row.config[SemanticsProperties.StateDescription])

        // Not blocked: the tap launches normally and the system shows its own explanation.
        compose.onNodeWithText("Frozen").performClick()
        assertTrue(events.any { it is HomeEvent.AppLaunchRequested && it.app == frozen })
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
}
