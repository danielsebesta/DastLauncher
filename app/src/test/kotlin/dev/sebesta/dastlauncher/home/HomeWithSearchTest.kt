package dev.sebesta.dastlauncher.home

import android.content.Intent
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
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.android.controller.ActivityController

/** Home to search and back, with stand-ins for the two screens so that only the host is under test. */
@RunWith(RobolectricTestRunner::class)
class HomeWithSearchTest {
    @get:Rule
    val composeRule = createEmptyComposeRule()

    private lateinit var activity: ActivityController<ComponentActivity>
    private var searchClosedByScreen = 0

    private fun show() {
        activity = Robolectric.buildActivity(ComponentActivity::class.java).setup()
        activity.get().setContent {
            DastLauncherTheme {
                HomeWithSearch(
                    home = { onOpenSearch, _, modifier -> HomeStandIn(onOpenSearch, modifier) },
                    search = { onClose -> SearchStandIn(onClose) },
                )
            }
        }
    }

    @Composable
    private fun HomeStandIn(onOpenSearch: () -> Unit, modifier: Modifier = Modifier) {
        Column(modifier) {
            Text("Home screen")
            Button(onClick = onOpenSearch) { Text("Ask for search") }
        }
    }

    @Composable
    private fun SearchStandIn(onClose: () -> Unit) {
        // The real SearchRoute registers its own Back callback and closes through its view model.
        BackHandler {
            searchClosedByScreen++
            onClose()
        }
        Text("Search screen")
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
}
