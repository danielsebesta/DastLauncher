package dev.sebesta.dastlauncher.feature.home.ui

import android.content.Context
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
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

/** Where the glance header's place sits on home: under the search button, above the favourites block. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h720dp-xxhdpi")
class HomeHeaderPlacementTest {
    @get:Rule
    val compose = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()

    private fun show() {
        compose.setContent {
            DastLauncherTheme {
                HomeScreen(
                    state = HomeUiState.Ready(
                        favouriteItems = PreviewData.favouriteItems,
                        sections = PreviewData.sections,
                        preferences = HomePreferences(),
                    ),
                    onEvent = {},
                    header = { Text(text = HEADER, modifier = Modifier.testTag(HEADER)) },
                )
            }
        }
    }

    @Test
    fun theHeaderSitsAboveTheFavouritesAndBelowTheSearchButton() {
        show()

        val header = compose.onNodeWithTag(HEADER).fetchSemanticsNode().boundsInRoot
        val search = compose
            .onNodeWithContentDescription(context.getString(R.string.home_action_search))
            .fetchSemanticsNode()
            .boundsInRoot
        val firstFavourite = compose
            .onAllNodesWithText(PreviewData.favourites.first().label)[0]
            .fetchSemanticsNode()
            .boundsInRoot

        assertTrue("header $header over search $search", header.top >= search.bottom)
        assertTrue("header $header over favourites $firstFavourite", header.bottom <= firstFavourite.top)
    }

    @Test
    fun theHeaderKeepsClearOfTheRailOnTheThumbSide() {
        show()

        val header = compose.onNodeWithTag(HEADER).fetchSemanticsNode().boundsInRoot
        val rail = compose
            .onNodeWithContentDescription(context.getString(R.string.home_rail_name))
            .fetchSemanticsNode()
            .boundsInRoot

        assertTrue("header $header ends before the rail at ${rail.left}", header.right <= rail.left)
    }

    private companion object {
        const val HEADER = "glance header"
    }
}
