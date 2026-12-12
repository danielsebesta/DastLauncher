package dev.sebesta.dastlauncher.feature.search

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import dev.sebesta.dastlauncher.feature.search.preview.SearchPreviewData
import dev.sebesta.dastlauncher.feature.search.preview.SearchPreviewTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
internal class SearchSuspendedAppTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val events = mutableListOf<SearchEvent>()

    // A suspended app is spoken as "Paused" (home design brief, section 11), and its tap still opens it:
    // the system shows its own explanation.
    @Test
    fun aSuspendedAppRowIsReadAsPausedAndStillOpens() {
        composeRule.setContent {
            SearchPreviewTheme { SearchScreen(state = SearchPreviewData.suspendedApp, onEvent = { events += it }) }
        }

        val row = composeRule.onNodeWithText("Frozen", useUnmergedTree = false).fetchSemanticsNode()
        assertEquals("Paused", row.config[SemanticsProperties.StateDescription])

        composeRule.onNodeWithText("Frozen").performClick()
        val click = events.filterIsInstance<SearchEvent.AppClicked>().single()
        assertEquals("Frozen", click.app.label)
    }
}
