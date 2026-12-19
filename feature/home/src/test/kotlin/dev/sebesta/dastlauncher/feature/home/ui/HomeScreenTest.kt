package dev.sebesta.dastlauncher.feature.home.ui

import android.content.Context
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppSection
import dev.sebesta.dastlauncher.core.model.PrivateSpace
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.data.media.MediaCardContent
import dev.sebesta.dastlauncher.data.media.MediaTrackIdentity
import dev.sebesta.dastlauncher.data.media.MediaTransportButtons
import dev.sebesta.dastlauncher.feature.home.HomeEvent
import dev.sebesta.dastlauncher.feature.home.HomeMediaCard
import dev.sebesta.dastlauncher.feature.home.HomeScreen
import dev.sebesta.dastlauncher.feature.home.HomeUiState
import dev.sebesta.dastlauncher.feature.home.R
import dev.sebesta.dastlauncher.feature.home.WorkApps
import dev.sebesta.dastlauncher.feature.home.data.HomePreferences
import dev.sebesta.dastlauncher.feature.home.data.PreviewData
import dev.sebesta.dastlauncher.feature.home.data.toHomeSection
import dev.sebesta.dastlauncher.feature.mediacard.MediaCardEvent
import dev.sebesta.dastlauncher.feature.mediacard.MediaCardMotion
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import dev.sebesta.dastlauncher.feature.mediacard.R as MediaCardR

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h720dp-xxhdpi")
class HomeScreenTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val events = mutableListOf<HomeEvent>()
    private val context: Context = ApplicationProvider.getApplicationContext()

    private fun string(id: Int, vararg args: Any) = context.getString(id, *args)

    private fun ready(
        thumbSide: ThumbSide = ThumbSide.Right,
        preferences: HomePreferences? = null,
    ) =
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

    private fun railProgress() = rail().fetchSemanticsNode().config[SemanticsProperties.ProgressBarRangeInfo].current

    private fun setRailProgress(entry: Float) {
        rail().performSemanticsAction(SemanticsActions.SetProgress) { it(entry) }
        compose.waitForIdle()
    }

    private fun headingTop(section: String) = compose
        .onNodeWithContentDescription(string(R.string.home_section_heading, section))
        .fetchSemanticsNode().boundsInRoot.top

    private fun rowTop(label: String) = compose.onNodeWithText(label).fetchSemanticsNode().boundsInRoot.top

    /** The column's top line with no header: 32 dp at 3 px per dp, where the header would start. */
    private val topLine = 96f

    private fun windowSize() = compose.onRoot().fetchSemanticsNode().boundsInRoot

    private fun actionButton() = compose.onNodeWithTag(HomeTestTags.ACTION_BUTTON)

    private fun noListShows() = headingNodes("A").isEmpty() && compose.onAllNodesWithText("Alarm")
        .fetchSemanticsNodes().isEmpty()

    @Test
    fun theRailIsASliderOverTheHomeEntryAndEverySection() {
        show(ready())

        val info = rail().fetchSemanticsNode().config[SemanticsProperties.ProgressBarRangeInfo]
        assertEquals(0f, info.current)
        // Favourites + every letter section + the terminal Settings gear.
        assertEquals((PreviewData.sections.size + 1).toFloat(), info.range.endInclusive)
    }

    @Test
    fun theRailReportsTheHomeEntryWhileTheHomeLayerIsShown() {
        show(ready())

        val description = rail().fetchSemanticsNode().config[SemanticsProperties.StateDescription]
        val expected = string(
            R.string.home_rail_state,
            string(R.string.home_rail_favourites),
            1,
            PreviewData.sections.size + 2,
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
    fun homeAtRestShowsNoSectionLettersAndNoListRows() {
        show(ready())

        assertTrue(noListShows())
    }

    @Test
    fun withFewFavouritesHomeAtRestStillShowsNoList() {
        show(ready().copy(favouriteItems = PreviewData.favouriteItems.take(2)))

        assertTrue(noListShows())
    }

    @Test
    fun rowsAreLeftAlignedWithTheSameStartMarginForBothThumbSides() {
        show(ready(ThumbSide.Right))
        assertEquals((24f - PLATE) * 3f, compose.onNodeWithText("Phone").fetchSemanticsNode().boundsInRoot.left, 1f)
    }

    @Test
    fun withTheRailOnTheLeftRowsStartAfterTheStripAndStayLeftAligned() {
        show(ready(ThumbSide.Left))

        assertEquals((48f + 8f - 8f) * 3f, compose.onNodeWithText("Phone").fetchSemanticsNode().boundsInRoot.left, 1f)
    }

    @Test
    fun aShortHeaderIsFollowedByTheFirstFavouriteAlignedWithTheRows() {
        show(ready(), header = { Text("Header", Modifier.testTag("header")) })
        val header = compose.onNodeWithTag("header").fetchSemanticsNode().boundsInRoot

        assertEquals(32f * 3f, header.top, 1f)
        assertEquals(header.bottom + HomeTokens.HeaderGap.value * 3f, rowTop("Phone"), 2f)
        // The glance header pads its lines by 8 dp itself, which brings its text to the rows' edge.
        assertEquals((24f - 8f) * 3f, header.left, 1f)
    }

    @Test
    fun aTallHeaderKeepsTheHeaderGapAboveTheFavourites() {
        show(ready(), header = { Text("Header", Modifier.testTag("header").height(300.dp)) })
        val header = compose.onNodeWithTag("header").fetchSemanticsNode().boundsInRoot

        // 16 dp under the header, then the row's own 8 dp of air above its 40 dp icon: 24 dp of free space here, and
        // 32 dp under the glance header, which pads its last line by 8 dp (design brief section 1).
        assertEquals(header.bottom + HomeTokens.HeaderGap.value * 3f, rowTop("Phone"), 2f)
    }

    @Test
    fun theHeaderAndTheFavouritesGoAwayWhileTheScrubbedSectionShows() {
        show(ready(), header = { Text("Header", Modifier.testTag("header")) })
        val line = rowTop("Phone")

        setRailProgress(3f)

        assertTrue(compose.onAllNodesWithText("Phone").fetchSemanticsNodes().isEmpty() || rowTop("Phone") < 0f)
        compose.onNodeWithTag("header").assertIsNotDisplayed()
        assertEquals(line, headingTop("C"), 1f)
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
    fun withNoFavouritesALineSaysSoAndTheListWaitsForTheRail() {
        show(ready().copy(favouriteItems = emptyList()))

        compose.onNodeWithText(string(R.string.home_empty_favourites)).assertIsDisplayed()
        assertTrue(noListShows())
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
        assertTrue(noListShows())
    }

    @Test
    fun theOpenListScrollsUpUnderTheFingerInsteadOfAskingForSearch() {
        show(ready())
        setRailProgress(2f)
        events.clear()

        compose.onNodeWithTag(HomeTestTags.APP_LIST).performTouchInput {
            swipeUp(startY = centerY + 300f, endY = centerY - 300f)
        }
        compose.waitForIdle()

        assertTrue(events.none { it == HomeEvent.OpenSearchRequested })
        assertTrue(railProgress() > 2f)
    }

    @Test
    fun scrollingTheOpenListBackToItsStartClosesIt() {
        show(ready())
        setRailProgress(2f)

        compose.onNodeWithTag(HomeTestTags.APP_LIST).performTouchInput {
            swipeDown(startY = top + 10f, endY = bottom - 10f)
        }
        compose.waitForIdle()
        compose.onNodeWithTag(HomeTestTags.APP_LIST).performTouchInput {
            swipeDown(startY = top + 10f, endY = bottom - 10f)
        }
        compose.waitForIdle()

        assertTrue(noListShows())
        assertEquals(topLine, rowTop("Phone"), 1f)
    }

    @Test
    fun backReturnsAScrolledColumnToRestAndDoesNothingAtRest() {
        show(ready())
        compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
        compose.waitForIdle()
        assertEquals(topLine, rowTop("Phone"), 1f)

        setRailProgress(3f)
        assertTrue(headingNodes("C").isNotEmpty())
        compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
        compose.waitForIdle()

        assertEquals(topLine, rowTop("Phone"), 1f)
        assertTrue(noListShows())
    }

    @Test
    fun theHomeRequestReturnsAScrolledColumnToRest() {
        var state by mutableStateOf<HomeUiState>(ready())
        compose.setContent { DastLauncherTheme { HomeScreen(state, onEvent = ::record) } }
        setRailProgress(3f)

        state = ready().copy(restRequests = 1)
        compose.waitForIdle()

        assertEquals(topLine, rowTop("Phone"), 1f)
        assertTrue(noListShows())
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
    fun swipingARowTowardTheMiddleOpensItsRowPopupByDefault() {
        show(ready(thumbSide = ThumbSide.Right))

        swipeRow("Phone", dxPx = -300f)

        assertTrue(rowPopupRequested("Phone"))
    }

    @Test
    fun withTheThumbOnTheLeftTheRowPopupOpensOnASwipeEitherWay() {
        show(ready(thumbSide = ThumbSide.Left))

        swipeRow("Phone", dxPx = -300f)
        assertEquals(1, events.count { it is HomeEvent.RowPopupRequested })

        swipeRow("Phone", dxPx = 300f)
        assertEquals(2, events.count { it is HomeEvent.RowPopupRequested })
    }

    private fun swipeEmptySpace(dyPx: Float) {
        compose.onRoot().performTouchInput {
            down(Offset(300f, BARE_WALLPAPER_Y))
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
    fun atRestSwipingUpOnAFavouriteAsksForSearchToo() {
        show(ready())

        compose.onNodeWithText("Phone").performTouchInput { swipeUp(startY = centerY, endY = centerY - 400f) }
        compose.waitForIdle()

        assertEquals(listOf<HomeEvent>(HomeEvent.OpenSearchRequested), events)
        assertEquals(topLine, rowTop("Phone"), 1f)
    }

    @Test
    fun withTheColumnScrolledAwayASwipeUpInTheHeaderZoneDoesNotAskForSearch() {
        show(ready())
        setRailProgress(3f)

        swipeEmptySpace(dyPx = -400f)

        assertTrue(events.none { it == HomeEvent.OpenSearchRequested })
    }

    @Test
    fun noLoneSearchIconSitsInATopCorner() {
        show(ready())

        val searchNodes = compose.onAllNodesWithContentDescription(string(R.string.home_action_search))
            .fetchSemanticsNodes()
        assertTrue(searchNodes.all { it.boundsInRoot.top > windowSize().height / 2 })
    }

    @Test
    fun tappingTheActionButtonAsksForSearch() {
        show(ready())

        actionButton().performClick()

        assertEquals(listOf<HomeEvent>(HomeEvent.OpenSearchRequested), events)
    }

    @Test
    fun swipingUpFromTheActionButtonAsksForTheCamera() {
        show(ready())

        actionButton().performTouchInput { swipeUp(startY = centerY, endY = centerY - 300f) }
        compose.waitForIdle()

        assertEquals(listOf<HomeEvent>(HomeEvent.CameraRequested), events)
    }

    @Test
    fun longPressingTheActionButtonOpensItsChooser() {
        show(ready())

        actionButton().performTouchInput { longClick() }
        compose.waitForIdle()

        assertEquals(listOf<HomeEvent>(HomeEvent.DastButtonChooserRequested), events)
    }

    @Test
    fun theActionButtonSitsInTheBottomCornerOnTheThumbSide() {
        show(ready(thumbSide = ThumbSide.Right))
        val button = actionButton().fetchSemanticsNode().boundsInRoot
        val window = windowSize()

        assertEquals(56f * 3f, button.width, 1f)
        assertEquals(window.right - 20f * 3f, button.right, 1f)
        assertEquals(window.bottom - 16f * 3f, button.bottom, 1f)
    }

    @Test
    fun theActionButtonMirrorsWithTheThumbSide() {
        show(ready(thumbSide = ThumbSide.Left))
        val button = actionButton().fetchSemanticsNode().boundsInRoot

        assertEquals(20f * 3f, button.left, 1f)
    }

    @Test
    fun theRailEndsAboveTheActionButton() {
        show(ready())

        // The strip reaches half a pitch, at most 20 dp, past the last glyph, which ends 88 dp above the bottom.
        assertTrue(rail().fetchSemanticsNode().boundsInRoot.bottom <= windowSize().bottom - (88f - 20f) * 3f + 1f)
    }

    @Test
    fun theActionButtonStaysWhileTheListIsOpen() {
        show(ready())
        setRailProgress(3f)

        actionButton().assertIsDisplayed()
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

    /** Shows [state] with the list opened on its first section, as the rail or the slider opens it. */
    private fun showOpenList(state: HomeUiState) {
        show(state)
        setRailProgress(1f)
        events.clear()
    }

    private fun listOnly(
        entries: List<AppEntry> = PreviewData.sections.first().entries,
        workApps: WorkApps? = null,
        privateSpace: PrivateSpace? = null,
    ) = ready().copy(
        favouriteItems = emptyList(),
        sections = listOf(AppSection("A", entries).toHomeSection()),
        workApps = workApps,
        privateSpace = privateSpace,
    )

    @Test
    fun aPausedWorkAppIsReadAsWorkAndPaused() {
        val teams = PreviewData.entry("Teams", "T", ProfileKind.Work, PreviewData.WORK_SERIAL)
            .copy(isProfilePaused = true)
        showOpenList(listOnly(entries = listOf(teams)))

        val row = compose.onNodeWithText("Teams", useUnmergedTree = false).fetchSemanticsNode()
        val expected = "${string(R.string.home_profile_work)}, ${string(R.string.home_tag_paused)}"
        assertEquals(expected, row.config[SemanticsProperties.StateDescription])
    }

    @Test
    fun aSuspendedAppIsReadAsPausedAndStillOpens() {
        val frozen = PreviewData.entry("Frozen", "A").copy(isSuspended = true)
        showOpenList(listOnly(entries = listOf(frozen)))

        val row = compose.onNodeWithText("Frozen", useUnmergedTree = false).fetchSemanticsNode()
        assertEquals(string(R.string.home_tag_paused), row.config[SemanticsProperties.StateDescription])

        // Not blocked: the tap launches normally and the system shows its own explanation.
        compose.onNodeWithText("Frozen").performClick()
        assertTrue(events.any { it is HomeEvent.AppLaunchRequested && it.app == frozen })
    }

    @Test
    fun aPlainPersonalAppHasNoStateDescription() {
        showOpenList(listOnly())

        val row = compose.onNodeWithText("Alarm", useUnmergedTree = false).fetchSemanticsNode()
        assertTrue(SemanticsProperties.StateDescription !in row.config)
    }

    @Test
    fun theWorkRowSwitchAsksForPausedWhenItIsOn() {
        showOpenList(listOnly(workApps = WorkApps(isPaused = false, canPause = true)))

        compose.onNodeWithText(string(R.string.home_work_apps_title)).performClick()

        assertEquals(listOf<HomeEvent>(HomeEvent.WorkAppsPausedChanged(paused = true)), events)
    }

    @Test
    fun theWorkRowSwitchIsDisabledWithAnExplanationWithoutTheHomeRole() {
        showOpenList(listOnly(workApps = WorkApps(isPaused = false, canPause = false)))

        compose.onNodeWithText(string(R.string.home_work_apps_needs_home_app)).assertExists()
        compose.onNodeWithText(string(R.string.home_work_apps_title)).performClick()

        assertTrue(events.isEmpty())
    }

    @Test
    fun aLockedPrivateSpaceShowsOnlyItsHeaderWithUnlock() {
        val locked =
            PrivateSpace(PreviewData.PRIVATE_SERIAL, isLocked = true, isHiddenWhenLocked = null, entries = emptyList())
        showOpenList(listOnly(privateSpace = locked))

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
        showOpenList(listOnly(privateSpace = unlocked))

        compose.onNodeWithText("Vault").assertExists()
        compose.onNodeWithText(string(R.string.home_private_lock)).performClick()

        assertEquals(listOf<HomeEvent>(HomeEvent.PrivateSpaceLockChanged(locked = true)), events)
    }

    @Test
    fun noPrivateSpaceMeansNothingAboutItIsShown() {
        showOpenList(listOnly())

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

    private fun mediaCard(title: String = "Song") = HomeMediaCard(
        content = MediaCardContent(
            packageName = "music.app",
            appLabel = "Music",
            title = title,
            artist = "Artist",
            track = MediaTrackIdentity("1", title, "Artist"),
            artwork = null,
            positionMs = 0,
            durationMs = 1_000,
            seekable = false,
            transport = MediaTransportButtons(
                previousEnabled = true,
                playPauseEnabled = true,
                isPlaying = true,
                nextEnabled = true,
                stopIncluded = false,
                stopEnabled = false,
            ),
            switcherIndex = null,
            switcherCount = 1,
        ),
        motion = MediaCardMotion.Stable,
    )

    @Test
    fun theMediaCardAppearsAboveTheFavouritesWhileSomethingPlays() {
        show(ready().copy(mediaCard = mediaCard()))
        compose.waitForIdle()

        compose.onNodeWithContentDescription("Song, Artist").assertIsDisplayed()
        compose.onNodeWithText("Phone").assertIsDisplayed()
    }

    @Test
    fun noMediaCardIsShownWithoutPlayback() {
        show(ready())

        compose.onAllNodesWithText("Song").assertCountEquals(0)
    }

    @Test
    fun theMediaCardTransportAsksHomeForPlaybackActions() {
        show(ready().copy(mediaCard = mediaCard()))
        compose.waitForIdle()

        compose.onAllNodesWithContentDescription(
            context.getString(MediaCardR.string.media_card_pause),
        ).onLast().performClick()
        compose.onNodeWithContentDescription(
            context.getString(MediaCardR.string.media_card_next),
        ).performClick()
        // The overflow menu lives in a popup window Robolectric does not expose to semantics lookups.
        compose.onNodeWithContentDescription(
            context.getString(MediaCardR.string.media_card_more_actions),
        ).assertIsDisplayed()

        assertTrue(events.contains(HomeEvent.MediaCardAction(MediaCardEvent.PlayPause)))
        assertTrue(events.contains(HomeEvent.MediaCardAction(MediaCardEvent.Next)))
    }
}

/**
 * How far a row's in-use plate reaches past its icon, in dp: row bounds start that far before the icon, which stays on
 * the 24 dp axis. Toward a strip on the left the plate reaches only across the 8 dp gap, never into the strip.
 */
private val PLATE = Sizes.RowPlateInset.value
