package dev.sebesta.dastlauncher.feature.home.ui

import android.content.Context
import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.feature.home.HomeEvent
import dev.sebesta.dastlauncher.feature.home.HomeScreen
import dev.sebesta.dastlauncher.feature.home.HomeUiState
import dev.sebesta.dastlauncher.feature.home.R
import dev.sebesta.dastlauncher.feature.home.data.HomePreferences
import dev.sebesta.dastlauncher.feature.home.data.PreviewData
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
        sections = PreviewData.sections,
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
    fun tappingTheSuggestionsCloseButtonDismissesItWithoutLaunching() {
        show(withSuggestions())

        val close = compose.onAllNodesWithContentDescription(
            string(R.string.home_suggestion_dismiss),
            useUnmergedTree = true,
        ).onFirst()
        val center = close.fetchSemanticsNode().boundsInRoot.center
        compose.onRoot().performTouchInput { click(center) }
        compose.waitForIdle()

        assertTrue(events.any { it is HomeEvent.SuggestionDismissed })
        assertTrue(events.none { it is HomeEvent.AppLaunchRequested })
    }

    @Test
    fun noSuggestionRowIsShownWithoutSuggestions() {
        show(ready())

        compose.onAllNodesWithContentDescription(string(R.string.home_suggestion_dismiss))
            .assertCountEquals(0)
    }
}
