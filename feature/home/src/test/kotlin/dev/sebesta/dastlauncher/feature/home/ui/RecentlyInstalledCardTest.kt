package dev.sebesta.dastlauncher.feature.home.ui

import android.content.Context
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.feature.home.R
import dev.sebesta.dastlauncher.feature.home.data.PreviewData
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h720dp-xxhdpi")
class RecentlyInstalledCardTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val opened = mutableListOf<AppEntry>()
    private val favourited = mutableListOf<AppEntry>()
    private val dismissed = mutableListOf<AppEntry>()

    private val camera = PreviewData.entry("Camera", "C")
    private val maps = PreviewData.entry("Maps", "M")

    private fun string(id: Int) = context.getString(id)

    private fun show(apps: List<AppEntry>) {
        compose.setContent {
            DastLauncherTheme {
                RecentlyInstalledCard(
                    apps = apps,
                    onOpen = { opened += it },
                    onAddToFavourites = { favourited += it },
                    onDismiss = { dismissed += it },
                )
            }
        }
    }

    @Test
    fun theCardListsEachAppWithIconActionsAndNoOpenButton() {
        show(listOf(camera, maps))

        compose.onNodeWithText(string(R.string.home_recently_installed_title)).assertIsDisplayed()
        compose.onNodeWithText("Camera").assertIsDisplayed()
        compose.onNodeWithText("Maps").assertIsDisplayed()
        compose.onAllNodesWithText(string(R.string.home_app_action_open)).assertCountEquals(0)
        compose.onAllNodesWithContentDescription(string(R.string.home_recently_installed_add_favourite))
            .assertCountEquals(2)
        compose.onAllNodesWithContentDescription(string(R.string.home_recently_installed_dismiss))
            .assertCountEquals(2)
    }

    @Test
    fun tappingTheRowOpensAndIconButtonsFavouriteAndDismiss() {
        show(listOf(camera, maps))

        compose.onNodeWithText("Maps").performClick()
        compose.onAllNodesWithContentDescription(string(R.string.home_recently_installed_add_favourite))[0]
            .performClick()
        compose.onAllNodesWithContentDescription(string(R.string.home_recently_installed_dismiss))[0]
            .performClick()

        assertEquals(listOf(maps), opened)
        assertEquals(listOf(camera), favourited)
        assertEquals(listOf(camera), dismissed)
    }

    @Test
    fun noAppsMeansNoCard() {
        show(emptyList())

        compose.onAllNodesWithText(string(R.string.home_recently_installed_title)).assertCountEquals(0)
    }
}
