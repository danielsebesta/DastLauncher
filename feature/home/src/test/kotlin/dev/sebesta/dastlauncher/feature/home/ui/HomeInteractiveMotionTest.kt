package dev.sebesta.dastlauncher.feature.home.ui

import android.content.Context
import androidx.activity.ComponentActivity
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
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
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h720dp-xxhdpi")
class HomeInteractiveMotionTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val events = mutableListOf<HomeEvent>()

    private fun ready() = HomeUiState.Ready(
        favouriteItems = PreviewData.favouriteItems,
        sections = PreviewData.homeSections,
        preferences = HomePreferences(),
    )

    private fun record(event: HomeEvent) {
        val settleSignal = event is HomeEvent.TouchEnded || event is HomeEvent.ColumnAtRestChanged ||
            event is HomeEvent.AppListOpenChanged
        if (!settleSignal) events += event
    }

    private fun show(reducedMotion: Boolean = false) {
        compose.setContent {
            DastLauncherTheme(reducedMotion = reducedMotion) {
                HomeScreen(ready(), onEvent = ::record)
            }
        }
        compose.waitForIdle()
    }

    private fun rowTop(label: String) = compose.onNodeWithText(label).fetchSemanticsNode().boundsInRoot.top

    private fun openListAt(entry: Float) {
        val rail = compose.onNodeWithContentDescription(context.getString(R.string.home_rail_name))
        rail.performSemanticsAction(SemanticsActions.SetProgress) { it(entry) }
        compose.waitForIdle()
    }

    @Test
    fun draggingDownMovesHomeAndReleasingReturnsItToRest() {
        show()
        val restTop = rowTop("Phone")

        compose.onRoot().performTouchInput {
            down(Offset(300f, BARE_WALLPAPER_Y))
            moveBy(Offset(0f, 120f))
        }
        compose.waitForIdle()

        val draggedTop = rowTop("Phone")
        assertTrue("dragged top $draggedTop should be below rest top $restTop", draggedTop > restTop + 20f)

        compose.onRoot().performTouchInput { up() }
        compose.waitForIdle()

        assertEquals(restTop, rowTop("Phone"), 1f)
    }

    @Test
    fun aPartialUpDragLiftsHomeWithTheDragAndReturningTheFingerLowersItAgain() {
        show()
        val restTop = rowTop("Phone")
        val phone = compose.onNodeWithText("Phone").fetchSemanticsNode().boundsInRoot

        compose.onRoot().performTouchInput {
            down(phone.center)
            moveBy(Offset(0f, -140f))
        }
        compose.waitForIdle()
        val liftedTop = rowTop("Phone")
        assertTrue("lifted top $liftedTop should be above rest top $restTop", liftedTop < restTop - 10f)

        compose.onRoot().performTouchInput { moveBy(Offset(0f, 140f)) }
        compose.waitForIdle()
        assertEquals(restTop, rowTop("Phone"), 1f)

        compose.onRoot().performTouchInput { up() }
        compose.waitForIdle()
        assertEquals(restTop, rowTop("Phone"), 1f)
    }

    @Test
    fun leavingAppListKeepsHomeMountedUnderItAndDropsHomeFromAbove() {
        show()
        val restTop = rowTop("Phone")
        openListAt(3f)

        compose.onNodeWithTag(HomeTestTags.HOME_REST_LAYER).assertExists()
        compose.onNodeWithText("Phone").assertDoesNotExist()

        compose.mainClock.autoAdvance = false
        compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
        compose.mainClock.advanceTimeByFrame()
        compose.mainClock.advanceTimeByFrame()
        val layer = compose.onNodeWithTag(HomeTestTags.HOME_REST_LAYER)
        layer.assertExists()
        assertTrue(layer.fetchSemanticsNode().boundsInRoot.top < 0f)

        compose.mainClock.advanceTimeBy(190L)
        compose.onNodeWithText("Phone").assertExists()
        compose.mainClock.autoAdvance = true
        compose.waitForIdle()
        assertEquals(restTop, rowTop("Phone"), 1f)
        compose.onNodeWithTag(HomeTestTags.HOME_REST_LAYER).assertDoesNotExist()
    }

    @Test
    fun homeSlowsDownBeforeItArrivesFromAbove() {
        show()
        openListAt(3f)
        compose.mainClock.autoAdvance = false
        compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }

        val tops = mutableListOf<Float>()
        while (compose.onAllNodesWithTag(HomeTestTags.HOME_REST_LAYER).fetchSemanticsNodes().isNotEmpty()) {
            tops += compose.onNodeWithTag(HomeTestTags.HOME_REST_LAYER).fetchSemanticsNode().boundsInRoot.top
            compose.mainClock.advanceTimeByFrame()
        }
        val steps = tops.zipWithNext { before, after -> after - before }

        assertTrue(steps.toString(), steps.last() < steps.max() / 3)
    }

    @Test
    fun leavingAppListWithReducedMotionSkipsTheDropAndClosesImmediately() {
        show(reducedMotion = true)
        val restTop = rowTop("Phone")
        openListAt(3f)

        compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
        compose.waitForIdle()

        assertEquals(restTop, rowTop("Phone"), 1f)
        compose.onNodeWithTag(HomeTestTags.HOME_REST_LAYER).assertDoesNotExist()
    }
}
