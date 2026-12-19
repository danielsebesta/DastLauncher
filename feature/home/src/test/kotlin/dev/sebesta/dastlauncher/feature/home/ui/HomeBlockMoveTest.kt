package dev.sebesta.dastlauncher.feature.home.ui

import android.content.Context
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.feature.home.HomeBlockEvent
import dev.sebesta.dastlauncher.feature.home.HomeEvent
import dev.sebesta.dastlauncher.feature.home.HomeScreen
import dev.sebesta.dastlauncher.feature.home.HomeUiState
import dev.sebesta.dastlauncher.feature.home.R
import dev.sebesta.dastlauncher.feature.home.data.PreviewData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** The edit mode of "Move clock & favourites": the handle, its non-gesture actions, reset and leaving. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h720dp-xxhdpi")
class HomeBlockMoveTest {
    @get:Rule
    val compose = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val events = mutableListOf<HomeEvent>()

    private fun show() {
        compose.setContent {
            DastLauncherTheme {
                HomeScreen(
                    state = HomeUiState.Ready(
                        favouriteItems = PreviewData.favouriteItems,
                        sections = PreviewData.homeSections,
                        movingBlock = true,
                    ),
                    onEvent = { events += it },
                    header = { Text(text = HEADER, modifier = Modifier.testTag(HEADER)) },
                )
            }
        }
    }

    private val blockEvents get() = events.filterIsInstance<HomeBlockEvent>()

    private fun handle() = compose.onNodeWithContentDescription(context.getString(R.string.home_block_handle))

    private fun headerTop() = compose.onNodeWithTag(HEADER).fetchSemanticsNode().boundsInRoot.top

    private fun favouriteTop() = compose
        .onAllNodesWithText(PreviewData.favourites.first().label)[0]
        .fetchSemanticsNode()
        .boundsInRoot
        .top

    private fun perform(label: Int) {
        val name = context.getString(label)
        val action = handle().fetchSemanticsNode()
            .config[SemanticsActions.CustomActions]
            .first { it.label == name }
        compose.runOnUiThread { action.action() }
        compose.waitForIdle()
    }

    @Test
    fun moveDownMovesTheHeaderAndTheFavouritesTogetherAndStoresTheStep() {
        show()
        val header = headerTop()
        val favourite = favouriteTop()

        perform(R.string.home_app_action_move_down)

        assertEquals(header + STEP_PX, headerTop(), 1f)
        assertEquals(favourite + STEP_PX, favouriteTop(), 1f)
        assertEquals(listOf(HomeBlockEvent.Moved(STEP_DP)), blockEvents)
    }

    @Test
    fun moveUpStopsJustUnderTheStatusBar() {
        show()

        repeat(3) { perform(R.string.home_app_action_move_up) }

        assertEquals(TOP_GAP_PX, headerTop(), 1f)
        assertEquals(HomeBlockEvent.Moved(HIGHEST_DP), blockEvents.last())
    }

    @Test
    fun draggingTheHandleFarDownStopsWhereTheHeaderReachesItsShare() {
        show()

        handle().performTouchInput { swipeDown(startY = centerY, endY = centerY + FAR_PX) }
        compose.waitForIdle()

        assertEquals(WINDOW_PX * HomeTokens.BLOCK_MAX_TOP_SHARE, headerTop(), 1f)
        assertTrue(blockEvents.single() is HomeBlockEvent.Moved)
    }

    @Test
    fun resetReturnsTheBlockToItsPlace() {
        show()
        val header = headerTop()
        perform(R.string.home_app_action_move_down)

        compose.onNodeWithContentDescription(context.getString(R.string.home_block_reset)).performClick()
        compose.waitForIdle()

        assertEquals(header, headerTop(), 1f)
        assertEquals(HomeBlockEvent.Reset, blockEvents.last())
    }

    @Test
    fun aTapOutsideTheBarLeavesTheModeAndReachesNothingElse() {
        show()

        compose.onRoot().performTouchInput { click(Offset(centerX / 2f, favouriteTop())) }
        compose.waitForIdle()

        assertEquals(listOf(HomeBlockEvent.Done), blockEvents)
        assertTrue(events.none { it is HomeEvent.AppLaunchRequested })
    }

    private companion object {
        const val HEADER = "glance header"
        const val STEP_DP = 24
        const val STEP_PX = 72f
        const val HIGHEST_DP = -28
        const val TOP_GAP_PX = 12f
        const val WINDOW_PX = 2160f
        const val FAR_PX = 3000f
    }
}
