package dev.sebesta.dastlauncher.feature.home.ui

import android.content.Context
import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.model.AppSection
import dev.sebesta.dastlauncher.core.model.PrivateSpace
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.feature.home.HomeEvent
import dev.sebesta.dastlauncher.feature.home.HomeScreen
import dev.sebesta.dastlauncher.feature.home.HomeUiState
import dev.sebesta.dastlauncher.feature.home.PrivateSectionState
import dev.sebesta.dastlauncher.feature.home.R
import dev.sebesta.dastlauncher.feature.home.data.PreviewData
import dev.sebesta.dastlauncher.feature.home.data.toHomeSection
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** The private section of the list (app index spec rules 49 to 52): its row semantics, header actions, collapse. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h720dp-xxhdpi")
class HomePrivateSpaceScreenTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val events = mutableListOf<HomeEvent>()
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val vault = PreviewData.entry("Vault", "V", ProfileKind.Private, PreviewData.PRIVATE_SERIAL)
    private val unlocked = PrivateSpace(PreviewData.PRIVATE_SERIAL, false, null, listOf(vault))

    private fun string(id: Int) = context.getString(id)

    private fun record(event: HomeEvent) {
        val settleSignal = event is HomeEvent.TouchEnded || event is HomeEvent.ColumnAtRestChanged ||
            event is HomeEvent.AppListOpenChanged
        if (!settleSignal) events += event
    }

    private fun listOnly() = HomeUiState.Ready(
        favouriteItems = emptyList(),
        sections = listOf(AppSection("A", PreviewData.sections.first().entries).toHomeSection()),
        privateSpace = unlocked,
    )

    private fun openList() {
        compose.onNodeWithContentDescription(string(R.string.home_rail_name))
            .performSemanticsAction(SemanticsActions.SetProgress) { it(1f) }
        compose.waitForIdle()
        events.clear()
    }

    @Test
    fun aPrivateAppIsReadAsPrivate() {
        compose.setContent { DastLauncherTheme { HomeScreen(listOnly(), onEvent = ::record) } }
        openList()

        val row = compose.onNodeWithText("Vault", useUnmergedTree = false).fetchSemanticsNode()
        assertEquals(string(R.string.home_profile_private), row.config[SemanticsProperties.StateDescription])
    }

    @Test
    fun anUnlockedHeaderOffersInstallAndCanCollapseItsApps() {
        var expanded by mutableStateOf(true)
        compose.setContent {
            val shown = listOnly().copy(privateSection = PrivateSectionState(expanded, offersSettings = true))
            DastLauncherTheme {
                HomeScreen(shown, onEvent = { event ->
                    if (event is HomeEvent.PrivateSpaceExpandedChanged) expanded = event.expanded
                    record(event)
                })
            }
        }
        openList()

        compose.onNodeWithText("Vault").assertExists()
        compose.onNodeWithText(string(R.string.home_private_install)).performClick()
        compose.onNodeWithTag(HomeTestTags.PRIVATE_SETTINGS).performClick()
        compose.onNodeWithContentDescription(string(R.string.home_private_collapse)).performClick()

        compose.onAllNodesWithText("Vault").assertCountEquals(0)
        compose.onNodeWithText(string(R.string.home_private_title)).assertExists()
        compose.onNodeWithContentDescription(string(R.string.home_private_expand)).assertExists()
        assertEquals(
            listOf(
                HomeEvent.PrivateSpaceInstallApps,
                HomeEvent.PrivateSpaceSettings,
                HomeEvent.PrivateSpaceExpandedChanged(expanded = false),
            ),
            events,
        )
    }
}
