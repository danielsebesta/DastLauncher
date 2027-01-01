package dev.sebesta.dastlauncher.feature.home.ui

import android.content.Context
import android.content.Intent
import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTouchInput
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.feature.home.HomeEvent
import dev.sebesta.dastlauncher.feature.home.HomeFavourite
import dev.sebesta.dastlauncher.feature.home.HomeListRow
import dev.sebesta.dastlauncher.feature.home.HomeScreen
import dev.sebesta.dastlauncher.feature.home.HomeUiState
import dev.sebesta.dastlauncher.feature.home.ModeSwitcherState
import dev.sebesta.dastlauncher.feature.home.R
import dev.sebesta.dastlauncher.feature.home.dastbutton.DastButtonState
import dev.sebesta.dastlauncher.feature.home.data.HomePreferences
import dev.sebesta.dastlauncher.feature.home.data.PreviewData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h720dp-xxhdpi")
class HomeReorderModeTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val events = mutableListOf<HomeEvent>()
    private val phone = PreviewData.favourites.first { it.label == "Phone" }
    private val messages = PreviewData.favourites.first { it.label == "Messages" }

    private var state by mutableStateOf(ready())

    private fun ready() = HomeUiState.Ready(
        favouriteItems = PreviewData.favouriteItems,
        sections = PreviewData.homeSections,
        preferences = HomePreferences(),
        dastButton = DastButtonState(),
    )

    private fun string(id: Int) = context.getString(id)

    private fun record(event: HomeEvent) {
        events += event
        when (event) {
            HomeEvent.EditFavouritesRequested ->
                state = state.copy(editingFavourites = true, homeMenuOpen = false, optionsFor = null)

            HomeEvent.EditFavouritesDismissed -> state = state.copy(editingFavourites = false)

            HomeEvent.HomeMenuDismissed -> state = state.copy(homeMenuOpen = false)

            is HomeEvent.AddFavourite ->
                state = state.copy(favouriteItems = state.favouriteItems + HomeFavourite.App(event.app))

            is HomeEvent.UntickFavourite ->
                state = state.copy(favouriteItems = state.favouriteItems - HomeFavourite.App(event.app))

            is HomeEvent.Reorder -> state = state.copy(favouriteItems = moved(state.favouriteItems, event))

            else -> Unit
        }
    }

    private fun moved(favourites: List<HomeFavourite>, event: HomeEvent.Reorder): List<HomeFavourite> {
        val rows = favourites.toMutableList()
        val from = rows.indexOfFirst { favouriteRowKey(it) == event.movedKey }
        val to = rows.indexOfFirst { favouriteRowKey(it) == event.anchorKey }
        if (from < 0 || to < 0) return favourites
        val item = rows.removeAt(from)
        rows.add(to.coerceIn(0, rows.size), item)
        return rows
    }

    private fun show(initial: HomeUiState.Ready = ready(), reducedMotion: Boolean = false) {
        state = initial
        compose.setContent {
            DastLauncherTheme(reducedMotion = reducedMotion) {
                HomeScreen(state, onEvent = ::record)
            }
        }
        compose.waitForIdle()
    }

    private fun rowTop(label: String) = compose.onNodeWithText(label).fetchSemanticsNode().boundsInRoot.top

    @Test
    fun aNormalHomeDragNeverReordersAndLongPressOnlyOpensTheSheet() {
        show()

        compose.onNodeWithText("Phone").performTouchInput { longClick() }
        compose.waitForIdle()
        assertTrue(events.any { it is HomeEvent.AppOptionsRequested && it.app == phone })
        assertTrue(events.none { it is HomeEvent.Reorder })

        events.clear()
        compose.onNodeWithText("Phone").performTouchInput {
            down(center)
            moveBy(Offset(0f, -120f))
            moveBy(Offset(0f, -160f))
            up()
        }
        compose.waitForIdle()

        assertTrue(events.none { it is HomeEvent.Reorder })
        assertEquals(PreviewData.favouriteItems, state.favouriteItems)
    }

    @Test
    fun reorderModeOpensFromTheMenuAndHidesTheRailAndActionButton() {
        show(ready().copy(homeMenuOpen = true))

        compose.onNodeWithText(string(R.string.home_menu_edit_favourites)).performClick()
        compose.waitForIdle()

        assertTrue(events.contains(HomeEvent.EditFavouritesRequested))
        assertTrue(state.editingFavourites)
        compose.onNodeWithTag(HomeTestTags.REORDER_DONE).assertIsDisplayed()
        compose.onNodeWithTag(HomeTestTags.reorderHandle(rowId(phone.id)), useUnmergedTree = true)
            .assertIsDisplayed()
        compose.onNodeWithTag(HomeTestTags.ACTION_BUTTON).assertDoesNotExist()
        compose.onNodeWithContentDescription(string(R.string.home_rail_name)).assertDoesNotExist()
    }

    @Test
    fun theAccessibleMoveActionReordersRowsAndTheOrderSurvivesDone() {
        show(ready().copy(editingFavourites = true))
        val moveDown = string(R.string.home_app_action_move_down)
        val row = compose.onNodeWithTag(HomeTestTags.appRow(rowId(phone.id)))

        val action = row.fetchSemanticsNode().config[SemanticsActions.CustomActions]
            .first { it.label == moveDown }
        compose.runOnIdle { action.action() }
        compose.waitForIdle()

        val reorder = events.filterIsInstance<HomeEvent.Reorder>().last()
        assertEquals(rowId(phone.id), reorder.movedKey)
        assertEquals(rowId(messages.id), reorder.anchorKey)
        assertTrue(rowTop("Messages") < rowTop("Phone"))

        compose.onNodeWithTag(HomeTestTags.REORDER_DONE).performClick()
        compose.waitForIdle()

        assertFalse(state.editingFavourites)
        compose.onNodeWithTag(HomeTestTags.REORDER_DONE).assertDoesNotExist()
        compose.onNodeWithContentDescription(string(R.string.home_rail_name)).assertIsDisplayed()
        compose.onNodeWithTag(HomeTestTags.ACTION_BUTTON).assertIsDisplayed()
        assertTrue(rowTop("Messages") < rowTop("Phone"))
    }

    @Test
    fun favouritesCanBeReorderedWhileALauncherModeIsActive() {
        show(ready().copy(editingFavourites = true, modeSwitcher = ModeSwitcherState(activeModeName = "Work")))
        val moveDown = string(R.string.home_app_action_move_down)
        val row = compose.onNodeWithTag(HomeTestTags.appRow(rowId(phone.id)))

        val action = row.fetchSemanticsNode().config[SemanticsActions.CustomActions].first { it.label == moveDown }
        compose.runOnIdle { action.action() }
        compose.waitForIdle()

        assertEquals(rowId(phone.id), events.filterIsInstance<HomeEvent.Reorder>().last().movedKey)
    }

    @Test
    fun draggingARowImmediatelyReordersItAndTheOrderStaysAfterDone() {
        show(ready().copy(editingFavourites = true))

        compose.onNodeWithTag(HomeTestTags.appRow(rowId(phone.id))).performTouchInput {
            down(center)
            moveBy(Offset(0f, 80f))
            moveBy(Offset(0f, 300f))
            up()
        }
        compose.waitForIdle()

        val reorder = events.filterIsInstance<HomeEvent.Reorder>().lastOrNull()
        assertTrue(reorder != null && reorder.movedKey == rowId(phone.id))
        assertTrue(rowTop("Phone") > rowTop("Messages"))

        compose.onNodeWithTag(HomeTestTags.REORDER_DONE).performClick()
        compose.waitForIdle()

        assertFalse(state.editingFavourites)
        assertTrue(rowTop("Phone") > rowTop("Messages"))
    }

    @Test
    fun oneTapTakesAnAppOffTheFavouritesAndStaysInTheMode() {
        show(ready().copy(editingFavourites = true))

        compose.onNodeWithTag(HomeTestTags.reorderRemove(rowId(phone.id)), useUnmergedTree = true).performClick()
        compose.waitForIdle()

        assertEquals(phone.id, events.filterIsInstance<HomeEvent.RemoveFavourite>().single().app.id)
        assertTrue(state.editingFavourites)
    }

    @Test
    fun theOtherRowsGlideAndTheDroppedRowSettles() {
        show(ready().copy(editingFavourites = true))
        val phoneAtRest = rowTop("Phone")
        val messagesAtRest = rowTop("Messages")
        val rowHeight = messagesAtRest - phoneAtRest
        compose.mainClock.autoAdvance = false
        val row = compose.onNodeWithTag(HomeTestTags.appRow(rowId(phone.id)))

        row.performTouchInput {
            down(center)
            moveBy(Offset(0f, viewConfiguration.touchSlop + 1f))
        }
        advanceFrames(3)
        row.performTouchInput { moveBy(Offset(0f, rowHeight * 1.2f)) }
        advanceFrames(3)

        val gliding = rowTop("Messages")
        assertTrue("$gliding is not between", gliding < messagesAtRest - 1f && gliding > phoneAtRest + 1f)

        row.performTouchInput { up() }
        advanceFrames(2)
        assertTrue(rowTop("Phone") > messagesAtRest + 1f)

        compose.mainClock.autoAdvance = true
        compose.waitForIdle()
        assertEquals(phoneAtRest, rowTop("Messages"), 1f)
        assertEquals(messagesAtRest, rowTop("Phone"), 1f)
    }

    private fun advanceFrames(count: Int) = repeat(count) { compose.mainClock.advanceTimeByFrame() }

    @Test
    fun backLeavesReorderModeAndRestoresTheRail() {
        show(ready().copy(editingFavourites = true))

        compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
        compose.waitForIdle()

        assertTrue(events.contains(HomeEvent.EditFavouritesDismissed))
        assertFalse(state.editingFavourites)
        compose.onNodeWithContentDescription(string(R.string.home_rail_name)).assertIsDisplayed()
        compose.onNodeWithTag(HomeTestTags.REORDER_DONE).assertDoesNotExist()
    }

    @Test
    fun screenOffLeavesReorderModeSilently() {
        show(ready().copy(editingFavourites = true))

        compose.runOnUiThread { context.sendBroadcast(Intent(Intent.ACTION_SCREEN_OFF)) }
        compose.waitForIdle()

        assertTrue(events.contains(HomeEvent.EditFavouritesDismissed))
        assertFalse(state.editingFavourites)
        compose.onNodeWithContentDescription(string(R.string.home_rail_name)).assertIsDisplayed()
    }

    @Test
    fun reorderModeWorksWithReducedMotion() {
        show(ready().copy(editingFavourites = true), reducedMotion = true)

        compose.onNodeWithTag(HomeTestTags.reorderHandle(rowId(phone.id)), useUnmergedTree = true)
            .assertIsDisplayed()
        compose.onNodeWithTag(HomeTestTags.REORDER_DONE).performClick()
        compose.waitForIdle()

        assertFalse(state.editingFavourites)
        compose.onNodeWithContentDescription(string(R.string.home_rail_name)).assertIsDisplayed()
    }

    @Test
    fun appsAreAddedAndRemovedWithoutLeavingReorderMode() {
        val taken = PreviewData.favourites.map { it.id }.toSet()
        val added = PreviewData.homeSections.flatMap { it.rows }.filterIsInstance<HomeListRow.App>()
            .first { it.entry.id !in taken }.entry
        show(ready().copy(editingFavourites = true))

        compose.onNodeWithTag(HomeTestTags.REORDER_ADD).performClick()
        compose.waitForIdle()
        val row = isToggleable() and hasText(added.label)
        compose.onNodeWithTag(HomeTestTags.APP_PICKER).performScrollToNode(row)
        compose.onNode(row).assertIsOff().performClick()
        compose.waitForIdle()

        assertTrue(HomeEvent.AddFavourite(added) in events)
        assertEquals(HomeFavourite.App(added), state.favouriteItems.last())
        compose.onNode(row).assertIsOn().performClick()
        compose.waitForIdle()

        assertTrue(HomeEvent.UntickFavourite(added) in events)
        assertEquals(PreviewData.favouriteItems, state.favouriteItems)
        assertTrue(state.editingFavourites)
    }
}
