package dev.sebesta.dastlauncher.feature.home.ui

import android.content.Context
import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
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

/** Home shows the corner button only when the setting is on, and the button opens the sheet (parity X5). */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h720dp-xxhdpi")
class CornerActionsHomeTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val events = mutableListOf<HomeEvent>()

    private var state by mutableStateOf(ready(enabled = false))

    private fun string(id: Int) = context.getString(id)

    private fun ready(enabled: Boolean, open: Boolean = false) = HomeUiState.Ready(
        favouriteItems = PreviewData.favouriteItems,
        sections = PreviewData.sections,
        preferences = HomePreferences(cornerActionEnabled = enabled),
        cornerActionsOpen = open,
    )

    private fun record(event: HomeEvent) {
        val settleSignal = event is HomeEvent.TouchEnded ||
            event is HomeEvent.ColumnAtRestChanged ||
            event is HomeEvent.AppListOpenChanged
        if (!settleSignal) events += event
        when (event) {
            HomeEvent.CornerActionsRequested -> state = state.copy(cornerActionsOpen = true)

            HomeEvent.CornerActionsDismissed,
            HomeEvent.OpenAppListRequested,
            -> state = state.copy(cornerActionsOpen = false)

            else -> Unit
        }
    }

    private fun show(enabled: Boolean, open: Boolean = false) {
        state = ready(enabled = enabled, open = open)
        events.clear()
        compose.setContent {
            DastLauncherTheme { HomeScreen(state, onEvent = ::record) }
        }
    }

    private fun button() = compose.onNodeWithTag(HomeTestTags.CORNER_ACTION_BUTTON)

    @Test
    fun theButtonIsAbsentWhileTheSettingIsOff() {
        show(enabled = false)

        button().assertDoesNotExist()
    }

    @Test
    fun theButtonAsksForTheSheetAndTheSheetShowsItsActions() {
        show(enabled = true)

        button().assertIsDisplayed().performClick()

        assertEquals(listOf(HomeEvent.CornerActionsRequested), events)
        assertTrue(state.cornerActionsOpen)
        compose.onNodeWithText(string(R.string.home_corner_actions)).assertIsDisplayed()
        compose.onNodeWithText(string(R.string.home_action_search)).assertIsDisplayed()
    }

    @Test
    fun anOpenSheetCountsAsCoveringHome() {
        show(enabled = true, open = true)

        assertTrue(state.sheetOpen)
        compose.onNodeWithText(string(R.string.home_corner_actions)).assertIsDisplayed()
    }
}
