package dev.sebesta.dastlauncher.home

import android.content.Intent
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import dev.sebesta.dastlauncher.HomeActivity
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.feature.home.HomeSearchTransition
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.android.controller.ActivityController

@RunWith(RobolectricTestRunner::class)
class HomeWithSearchTest {
    @get:Rule
    val composeRule = createEmptyComposeRule()

    private lateinit var activity: ActivityController<ComponentActivity>
    private lateinit var homeActivity: ActivityController<HomeActivity>
    private var searchClosedByScreen = 0
    private var openProgress: () -> Float = { 0f }

    private fun show() {
        activity = Robolectric.buildActivity(ComponentActivity::class.java).setup()
        activity.get().setContent {
            DastLauncherTheme {
                HomeWithSearch(
                    home = { onOpenSearch, _, modifier, _ -> HomeStandIn(onOpenSearch, modifier) },
                    search = { initialText, onClose, progress, _ ->
                        openProgress = progress
                        SearchStandIn(initialText, onClose)
                    },
                )
            }
        }
    }

    private fun showOnHomeActivity() {
        homeActivity = Robolectric.buildActivity(HomeActivity::class.java).setup()
        homeActivity.get().setContent {
            DastLauncherTheme {
                HomeWithSearch(
                    home = { onOpenSearch, _, modifier, _ -> HomeStandIn(onOpenSearch, modifier) },
                    search = { initialText, onClose, _, _ -> SearchStandIn(initialText, onClose) },
                )
            }
        }
        composeRule.waitForIdle()
    }

    private lateinit var transitionRef: HomeSearchTransition

    private fun showWithSearchDrag() {
        activity = Robolectric.buildActivity(ComponentActivity::class.java).setup()
        activity.get().setContent {
            DastLauncherTheme {
                HomeWithSearch(
                    home = { _, _, modifier, transition ->
                        transitionRef = transition
                        Column(modifier) {
                            Text("Home screen")
                            Button(
                                onClick = {
                                    transition.beginDrag()
                                    transition.dragTo(0.5f)
                                },
                            ) { Text("Preview search") }
                        }
                    },
                    search = { _, onClose, _, keyboardEnabled ->
                        SearchStandIn("", onClose)
                        if (keyboardEnabled) Text("Keyboard ready")
                    },
                )
            }
        }
    }

    private fun pressKey(keyCode: Int, metaState: Int = 0) {
        homeActivity.get().onKeyDown(keyCode, KeyEvent(0L, 0L, KeyEvent.ACTION_DOWN, keyCode, 0, metaState))
        composeRule.waitForIdle()
    }

    @Composable
    private fun HomeStandIn(onOpenSearch: (String) -> Unit, modifier: Modifier = Modifier) {
        Column(modifier) {
            Text("Home screen")
            Button(onClick = { onOpenSearch("") }) { Text("Ask for search") }
        }
    }

    @Composable
    private fun SearchStandIn(initialText: String, onClose: (quietly: Boolean) -> Unit) {
        BackHandler {
            searchClosedByScreen++
            onClose(false)
        }
        Column {
            Text("Search screen")
            if (initialText.isNotEmpty()) Text("Opened with $initialText")
            Button(onClick = { onClose(true) }) { Text("Leave quietly") }
        }
    }

    private fun pressBack() {
        activity.get().onBackPressedDispatcher.onBackPressed()
        composeRule.waitForIdle()
    }

    private fun pressHome() {
        val homeButton = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        activity.newIntent(homeButton)
        composeRule.waitForIdle()
    }

    private fun assertSearchOpen() {
        composeRule.onNodeWithText("Search screen").assertIsDisplayed()
    }

    private fun assertSearchClosed() {
        composeRule.onNodeWithText("Search screen").assertDoesNotExist()
        composeRule.onNodeWithText("Home screen").assertIsDisplayed()
    }

    @Test
    fun homeIsShownFirstAndSearchIsNot() {
        show()

        assertSearchClosed()
    }

    @Test
    fun askingForSearchShowsItOverHome() {
        show()

        composeRule.onNodeWithText("Ask for search").performClick()
        composeRule.waitForIdle()

        assertSearchOpen()
    }

    @Test
    fun searchStartsUnopenedAndSettlesFullyOpen() {
        show()
        composeRule.mainClock.autoAdvance = false

        composeRule.onNodeWithText("Ask for search").performClick()
        composeRule.mainClock.advanceTimeByFrame()
        composeRule.runOnIdle { assertTrue(openProgress() < 0.1f) }

        composeRule.mainClock.autoAdvance = true
        composeRule.waitForIdle()
        assertEquals(1f, openProgress(), 0f)
    }

    @Test
    fun backClosesSearchAndHomeIsAsItWas() {
        show()
        composeRule.onNodeWithText("Ask for search").performClick()
        composeRule.waitForIdle()

        pressBack()

        assertSearchClosed()
        assertEquals(1, searchClosedByScreen)
    }

    @Test
    fun backOnHomeAtRestRunsNothing() {
        show()

        pressBack()

        assertSearchClosed()
        assertEquals(0, searchClosedByScreen)
    }

    @Test
    fun theHomeButtonClosesSearch() {
        show()
        composeRule.onNodeWithText("Ask for search").performClick()
        composeRule.waitForIdle()

        pressHome()

        assertSearchClosed()
    }

    @Test
    fun aQuietLeaveShowsHomeAtOnceWithoutTheFade() {
        show()
        composeRule.onNodeWithText("Ask for search").performClick()
        composeRule.waitForIdle()
        composeRule.mainClock.autoAdvance = false

        composeRule.onNodeWithText("Leave quietly").performClick()
        composeRule.mainClock.advanceTimeByFrame()
        composeRule.mainClock.advanceTimeByFrame()

        composeRule.onNodeWithText("Search screen").assertDoesNotExist()
        composeRule.onNodeWithText("Home screen").assertIsDisplayed()
        composeRule.mainClock.autoAdvance = true
    }

    @Test
    fun searchCanBeOpenedAgainAfterItWasClosed() {
        show()
        composeRule.onNodeWithText("Ask for search").performClick()
        composeRule.waitForIdle()
        pressBack()

        composeRule.onNodeWithText("Ask for search").performClick()
        composeRule.waitForIdle()

        assertSearchOpen()
    }

    @Test
    fun homeIsHiddenFromScreenReadersWhileSearchIsOpen() {
        show()
        composeRule.onNodeWithText("Ask for search").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithText("Home screen").assertDoesNotExist()
    }

    @Test
    fun theSearchKeyOnHomeOpensSearch() {
        showOnHomeActivity()

        pressKey(KeyEvent.KEYCODE_SEARCH)

        assertSearchOpen()
    }

    @Test
    fun theKeyboardOpensWhenTheDragCommitsAndNotBefore() {
        showWithSearchDrag()

        composeRule.onNodeWithText("Preview search").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithText("Search screen").assertIsDisplayed()
        composeRule.onNodeWithText("Keyboard ready").assertDoesNotExist()

        composeRule.mainClock.autoAdvance = false
        activity.get().runOnUiThread { transitionRef.release(commit = true, reducedMotion = false) }
        repeat(2) { composeRule.mainClock.advanceTimeByFrame() }

        composeRule.onNodeWithText("Keyboard ready").assertExists()
        assertTrue(transitionRef.progress.floatValue < 1f)
    }

    @Test
    fun ctrlFOnHomeOpensSearch() {
        showOnHomeActivity()

        pressKey(KeyEvent.KEYCODE_F, KeyEvent.META_CTRL_ON)

        assertSearchOpen()
    }

    @Test
    fun aCharacterATypedKeyProducedOpensSearchWithIt() {
        showOnHomeActivity()

        checkNotNull(homeActivity.get().searchKeyListener).invoke("k")
        composeRule.waitForIdle()

        composeRule.onNodeWithText("Opened with k").assertIsDisplayed()
    }

    @Test
    fun aKeyThatIsNotForSearchLeavesHomeAlone() {
        showOnHomeActivity()

        pressKey(KeyEvent.KEYCODE_VOLUME_UP)

        assertSearchClosed()
    }
}
