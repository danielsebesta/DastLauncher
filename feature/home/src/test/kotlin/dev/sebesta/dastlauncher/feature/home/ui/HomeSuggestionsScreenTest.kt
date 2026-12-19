package dev.sebesta.dastlauncher.feature.home.ui

import android.content.Context
import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.swipeRight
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

/** Parity H5 on the home surface: suggestion rows at the end of the favourites, dismissible by touch and TalkBack. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h720dp-xxhdpi")
class HomeSuggestionsScreenTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val events = mutableListOf<HomeEvent>()
    private val context: Context = ApplicationProvider.getApplicationContext()

    private fun string(id: Int) = context.getString(id)

    private fun ready() = HomeUiState.Ready(
        favouriteItems = PreviewData.favouriteItems,
        sections = PreviewData.homeSections,
        preferences = HomePreferences(),
    )

    // The Home-press settle signals ride the same event stream but are not user actions; these tests assert actions.
    private fun record(event: HomeEvent) {
        val settleSignal = event is HomeEvent.TouchEnded || event is HomeEvent.ColumnAtRestChanged ||
            event is HomeEvent.AppListOpenChanged
        if (!settleSignal) events += event
    }

    private fun show(state: HomeUiState.Ready, header: @Composable () -> Unit = {}) {
        compose.setContent { DastLauncherTheme { HomeScreen(state, onEvent = ::record, header = header) } }
    }

    private fun rowTop(label: String) = compose.onNodeWithText(label).fetchSemanticsNode().boundsInRoot.top

    /** Three favourites, so the suggestion rows stay on the first screen, clear of the action button. */
    private fun withSuggestions() = ready().copy(
        favouriteItems = PreviewData.favouriteItems.take(3),
        suggestedApps = PreviewData.suggestedApps,
    )

    @Test
    fun aSuggestionRowSitsAtTheEndOfTheFavouritesWithADismissAction() {
        val spotify = PreviewData.suggestedApps.first()
        show(withSuggestions())

        compose.onNodeWithText("Spotify").assertIsDisplayed()
        assertTrue(rowTop("Spotify") > rowTop("Browser"))

        val row = compose.onNodeWithText("Spotify", useUnmergedTree = false).fetchSemanticsNode()
        val dismiss = row.config[androidx.compose.ui.semantics.SemanticsActions.CustomActions]
            .first { it.label == string(R.string.home_suggestion_dismiss) }
        compose.runOnUiThread { dismiss.action() }

        assertTrue(events.any { it is HomeEvent.SuggestionDismissed && it.app == spotify })
    }

    @Test
    fun swipingASuggestionRowEitherWayDismissesItWithoutLaunching() {
        val spotify = PreviewData.suggestedApps.first()
        show(withSuggestions())

        compose.onNodeWithText("Spotify").performTouchInput { swipeLeft() }
        compose.waitForIdle()
        compose.onNodeWithText("Spotify").performTouchInput { swipeRight() }
        compose.waitForIdle()

        assertEquals(2, events.count { it is HomeEvent.SuggestionDismissed && it.app == spotify })
        assertTrue(events.none { it is HomeEvent.AppLaunchRequested })
    }

    @Test
    fun noSuggestionRowIsShownWithoutSuggestions() {
        show(ready())

        compose.onAllNodesWithText(string(R.string.home_suggestions_heading)).assertCountEquals(0)
        compose.onAllNodesWithText(PreviewData.suggestedApps.first().label).assertCountEquals(0)
    }
}
