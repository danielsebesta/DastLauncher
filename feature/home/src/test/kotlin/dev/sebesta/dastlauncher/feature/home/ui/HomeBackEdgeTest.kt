package dev.sebesta.dastlauncher.feature.home.ui

import android.graphics.Rect
import android.view.View
import android.view.ViewGroup
import androidx.activity.BackEventCompat
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedDispatcher
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.core.graphics.Insets
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.feature.home.BreakerPause
import dev.sebesta.dastlauncher.feature.home.HomeListRow
import dev.sebesta.dastlauncher.feature.home.HomeScreen
import dev.sebesta.dastlauncher.feature.home.HomeUiState
import dev.sebesta.dastlauncher.feature.home.data.HomePreferences
import dev.sebesta.dastlauncher.feature.home.data.PreviewData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w640dp-h640dp-xxhdpi")
class HomeBackEdgeTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private var state by mutableStateOf(HomeUiState.Ready(emptyList(), emptyList()))
    private var window by mutableStateOf(DpSize(360.dp, 640.dp))
    private var covered by mutableStateOf(false)

    private fun show(thumbSide: ThumbSide, gestureNavigation: Boolean = true, reducedMotion: Boolean = true) {
        state = HomeUiState.Ready(
            favouriteItems = PreviewData.favouriteItems,
            sections = PreviewData.homeSections,
            preferences = HomePreferences(thumbSide = thumbSide, showAlphabetOnHome = true),
        )
        compose.setContent {
            DastLauncherTheme(reducedMotion = reducedMotion) {
                HomeScreen(
                    state = state,
                    onEvent = {},
                    modifier = Modifier.requiredSize(window).testTag(WINDOW),
                    covered = covered,
                )
            }
        }
        dispatchBackEdges(if (gestureNavigation) BACK_EDGE_PX else 0)
    }

    private fun dispatchBackEdges(width: Int) {
        compose.runOnUiThread {
            val insets = WindowInsetsCompat.Builder()
                .setInsets(WindowInsetsCompat.Type.systemGestures(), Insets.of(width, 0, width, 0))
                .build()
            ViewCompat.dispatchApplyWindowInsets(compose.activity.window.decorView, insets)
        }
        compose.waitForIdle()
    }

    private fun exclusions(): List<Rect> {
        compose.waitForIdle()
        return compose.runOnUiThread { compose.activity.window.decorView.allExclusions() }
    }

    private fun View.allExclusions(): List<Rect> = systemGestureExclusionRects.map(::Rect) +
        if (this is ViewGroup) (0 until childCount).flatMap { getChildAt(it).allExclusions() } else emptyList()

    private fun assertRailShielded(thumbSide: ThumbSide) {
        val rail = compose.onNodeWithTag(HomeTestTags.RAIL).fetchSemanticsNode().boundsInRoot
        val excluded = exclusions().single()
        val window = compose.onNodeWithTag(WINDOW).fetchSemanticsNode().boundsInRoot
        assertEquals(rail.top, excluded.top.toFloat(), 1f)
        assertEquals(rail.bottom, excluded.bottom.toFloat(), 1f)
        if (thumbSide == ThumbSide.Right) {
            assertEquals(window.right, excluded.right.toFloat(), 1f)
        } else {
            assertEquals(window.left, excluded.left.toFloat(), 1f)
        }
    }

    private fun assertBackFree() = assertEquals(emptyList<Rect>(), exclusions())

    private fun jumpTo(entry: Int) {
        compose.onNodeWithTag(HomeTestTags.RAIL)
            .performSemanticsAction(SemanticsActions.SetProgress) { it(entry.toFloat()) }
        compose.waitForIdle()
    }

    private fun assertOnlyHomeIsShielded(thumbSide: ThumbSide) {
        show(thumbSide)
        assertRailShielded(thumbSide)
        jumpTo(2)
        assertBackFree()
        jumpTo(0)
        assertRailShielded(thumbSide)
    }

    @Test
    fun theOpenListFreesTheRightEdge() = assertOnlyHomeIsShielded(ThumbSide.Right)

    @Test
    fun theOpenListFreesTheLeftEdge() = assertOnlyHomeIsShielded(ThumbSide.Left)

    @Test
    fun searchFreesTheEdgeUntilItCloses() {
        show(ThumbSide.Right)
        covered = true
        assertBackFree()
        covered = false
        assertRailShielded(ThumbSide.Right)
    }

    @Test
    fun everythingBackClosesFreesTheEdge() {
        show(ThumbSide.Right)
        val home = state
        listOf(
            home.copy(homeMenuOpen = true),
            home.copy(editingFavourites = true),
            home.copy(movingBlock = true),
            home.copy(pausedPrompt = PreviewData.favourites.first()),
            home.copy(breakerPause = BreakerPause("App")),
        ).forEach { overlay ->
            state = overlay
            assertBackFree()
            state = home
            assertRailShielded(ThumbSide.Right)
        }
    }

    @Test
    fun theShieldFollowsTheThumbSide() {
        show(ThumbSide.Right)
        state = state.copy(preferences = state.preferences.copy(thumbSide = ThumbSide.Left))
        assertRailShielded(ThumbSide.Left)
    }

    @Test
    fun rotationMovesTheShield() {
        show(ThumbSide.Right)
        val upright = exclusions().single()
        window = DpSize(640.dp, 360.dp)
        assertNotEquals(upright, exclusions().single())
        assertRailShielded(ThumbSide.Right)
    }

    @Test
    fun buttonNavigationNeedsNoShield() {
        show(ThumbSide.Right, gestureNavigation = false)
        assertBackFree()
        dispatchBackEdges(BACK_EDGE_PX)
        assertRailShielded(ThumbSide.Right)
    }

    @Test
    fun aSwipeTheSystemTakesForBackLeavesTheListWhereItWas() {
        show(ThumbSide.Right)
        jumpTo(2)
        val rail = compose.onNodeWithTag(HomeTestTags.RAIL).fetchSemanticsNode()
        val place = rail.config[SemanticsProperties.StateDescription]
        val bounds = rail.boundsInRoot

        compose.onRoot().performTouchInput {
            down(Offset(bounds.right - 1f, bounds.top + bounds.height * LOW_ON_THE_RAIL))
            moveBy(Offset(-BACK_EDGE_PX.toFloat(), 0f))
            cancel()
        }
        compose.waitForIdle()

        val after = compose.onNodeWithTag(HomeTestTags.RAIL).fetchSemanticsNode()
        assertEquals(place, after.config[SemanticsProperties.StateDescription])
    }

    private fun place(): Pair<String, List<Pair<String, Offset>>> {
        compose.waitForIdle()
        val rail = compose.onNodeWithTag(HomeTestTags.RAIL).fetchSemanticsNode()
        val labels = PreviewData.homeSections.flatMap {
            it.rows
        }.filterIsInstance<HomeListRow.App>().map { it.entry.label }
        val rows = labels.distinct().flatMap { label ->
            compose.onAllNodesWithText(label).fetchSemanticsNodes().map { label to it.positionInRoot }
        }
        return rail.config[SemanticsProperties.StateDescription] to rows
    }

    private fun back(step: OnBackPressedDispatcher.() -> Unit) {
        compose.runOnUiThread { compose.activity.onBackPressedDispatcher.step() }
        compose.waitForIdle()
    }

    private fun event(progress: Float) = BackEventCompat(0f, 0f, progress, BackEventCompat.EDGE_LEFT)

    @Test
    fun theListStandsStillWhileABackGestureRunsAndAfterItIsCancelled() {
        show(ThumbSide.Right, reducedMotion = false)
        jumpTo(LETTER)
        val before = place()
        assertTrue(before.second.isNotEmpty())

        back { dispatchOnBackStarted(event(0f)) }
        for (progress in listOf(0.2f, 0.6f, 1f, 0.3f)) {
            back { dispatchOnBackProgressed(event(progress)) }
            assertEquals("at $progress", before, place())
        }
        back { dispatchOnBackCancelled() }

        assertEquals(before, place())
    }

    @Test
    fun aConfirmedBackGestureClosesTheListFromWhereItStood() {
        show(ThumbSide.Right, reducedMotion = false)
        val atRest = place()
        jumpTo(LETTER)
        assertNotEquals(atRest, place())

        back {
            dispatchOnBackStarted(event(0f))
            dispatchOnBackProgressed(event(1f))
        }
        back { onBackPressed() }

        assertEquals(atRest, place())
        assertRailShielded(ThumbSide.Right)
    }

    private fun letterWhereBackStarts(thumbSide: ThumbSide): Offset {
        val bounds = compose.onNodeWithTag(HomeTestTags.RAIL).fetchSemanticsNode().boundsInRoot
        val inside = BACK_EDGE_PX / 2f
        val x = if (thumbSide == ThumbSide.Right) bounds.right - inside else bounds.left + inside
        return Offset(x, bounds.top + bounds.height * LOW_ON_THE_RAIL)
    }

    private fun assertBackOnALetterMovesNothing(thumbSide: ThumbSide) {
        show(thumbSide)
        jumpTo(LETTER)
        val before = place()
        val inward = if (thumbSide == ThumbSide.Right) -BACK_EDGE_PX else BACK_EDGE_PX

        compose.onRoot().performTouchInput { down(letterWhereBackStarts(thumbSide)) }
        assertEquals(before, place())
        compose.onRoot().performTouchInput { moveBy(Offset(inward.toFloat(), 0f)) }
        assertEquals(before, place())
        compose.onNodeWithTag(HomeTestTags.RAIL_BUBBLE, useUnmergedTree = true).assertDoesNotExist()
        compose.onRoot().performTouchInput { cancel() }

        assertEquals(before, place())
    }

    @Test
    fun aBackGestureThatStartsOnALetterMovesNothingOnTheRight() = assertBackOnALetterMovesNothing(ThumbSide.Right)

    @Test
    fun aBackGestureThatStartsOnALetterMovesNothingOnTheLeft() = assertBackOnALetterMovesNothing(ThumbSide.Left)

    @Test
    fun aTapOnALetterInTheOpenListWorksWhereBackStarts() {
        show(ThumbSide.Right)
        jumpTo(LETTER)
        val before = place()

        compose.onRoot().performTouchInput {
            down(letterWhereBackStarts(ThumbSide.Right))
            up()
        }

        assertNotEquals(before.first, place().first)
    }

    @Test
    fun aScrubThatOpensTheListOutlivesTheShield() {
        show(ThumbSide.Right)
        val bounds = compose.onNodeWithTag(HomeTestTags.RAIL).fetchSemanticsNode().boundsInRoot
        compose.onRoot().performTouchInput { down(Offset(bounds.right - 1f, bounds.center.y)) }
        assertBackFree()
        compose.onRoot().performTouchInput { moveTo(Offset(bounds.left - BACK_EDGE_PX, bounds.center.y)) }
        compose.onNodeWithTag(HomeTestTags.RAIL_BUBBLE, useUnmergedTree = true).assertExists()
        compose.onRoot().performTouchInput { up() }
        assertBackFree()
    }

    private companion object {
        const val WINDOW = "window"
        const val BACK_EDGE_PX = 90
        const val LOW_ON_THE_RAIL = 0.8f
        const val LETTER = 2
    }
}
