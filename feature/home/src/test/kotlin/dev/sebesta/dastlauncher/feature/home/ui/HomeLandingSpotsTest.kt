package dev.sebesta.dastlauncher.feature.home.ui

import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performSemanticsAction
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.ui.launch.LaunchIconOwner
import dev.sebesta.dastlauncher.core.ui.launch.LaunchIcons
import dev.sebesta.dastlauncher.feature.home.HomeListRow
import dev.sebesta.dastlauncher.feature.home.HomeScreen
import dev.sebesta.dastlauncher.feature.home.HomeSection
import dev.sebesta.dastlauncher.feature.home.HomeUiState
import dev.sebesta.dastlauncher.feature.home.data.HomePreferences
import dev.sebesta.dastlauncher.feature.home.data.PreviewData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h720dp-xhdpi")
class HomeLandingSpotsTest {
    class IconActivity : ComponentActivity(), LaunchIconOwner {
        override val launchIcons = LaunchIcons()
    }

    @get:Rule
    val compose = createEmptyComposeRule()

    private val activity by lazy { Robolectric.buildActivity(IconActivity::class.java).setup().get() }
    private val icons get() = activity.launchIcons
    private val favourite = PreviewData.favourites.first().id
    private val section = PreviewData.homeSections.indexOfFirst { it.listedOnly() != null }
    private val listed = checkNotNull(PreviewData.homeSections[section].listedOnly())

    private fun HomeSection.listedOnly(): AppEntryId? =
        rows.filterIsInstance<HomeListRow.App>().map { it.entry.id }
            .firstOrNull { id -> PreviewData.favourites.none { it.id == id } }

    private fun show() {
        activity.setContent {
            DastLauncherTheme(reducedMotion = true) {
                HomeScreen(
                    state = HomeUiState.Ready(
                        favouriteItems = PreviewData.favouriteItems,
                        sections = PreviewData.homeSections,
                        preferences = HomePreferences(showAlphabetOnHome = true),
                    ),
                    onEvent = {},
                )
            }
        }
        compose.waitForIdle()
    }

    private fun jumpTo(entry: Int) {
        compose.onNodeWithTag(HomeTestTags.RAIL)
            .performSemanticsAction(SemanticsActions.SetProgress) { it(entry.toFloat()) }
        compose.waitForIdle()
    }

    private fun spotOf(id: AppEntryId) = icons.landingSpot { it == id }

    @Test
    fun aFavouriteOnHomeIsAPlaceToLand() {
        show()
        assertNotNull(spotOf(favourite))
    }

    @Test
    fun aRowOfTheOpenListIsPlacedButNeverALandingSpot() {
        show()
        jumpTo(section + 1)

        assertNotNull(icons.boundsOf(listed))
        assertNull(spotOf(listed))
    }

    @Test
    fun closingTheListForgetsItsRowsAndBringsTheFavouritesBack() {
        show()
        val atRest = checkNotNull(spotOf(favourite)).bounds
        jumpTo(section + 1)
        jumpTo(0)

        assertNull(icons.boundsOf(listed))
        assertEquals(atRest, checkNotNull(spotOf(favourite)).bounds)
    }
}
