package dev.sebesta.dastlauncher.feature.home.ui

import android.content.Context
import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.data.settings.DastButtonAction
import dev.sebesta.dastlauncher.feature.home.HomeEvent
import dev.sebesta.dastlauncher.feature.home.HomeScreen
import dev.sebesta.dastlauncher.feature.home.HomeUiState
import dev.sebesta.dastlauncher.feature.home.R
import dev.sebesta.dastlauncher.feature.home.dastbutton.DastButtonState
import dev.sebesta.dastlauncher.feature.home.data.PreviewData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Home draws one button in the corner, the Dast Button, and its Quick actions tap opens the X5 sheet. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h720dp-xxhdpi")
class DastButtonHomeTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val events = mutableListOf<HomeEvent>()

    private var state by mutableStateOf(ready(DastButtonState()))

    private fun string(id: Int) = context.getString(id)

    private fun ready(button: DastButtonState?) = HomeUiState.Ready(
        favouriteItems = PreviewData.favouriteItems,
        sections = PreviewData.homeSections,
        dastButton = button,
    )

    private fun record(event: HomeEvent) {
        val settleSignal = event is HomeEvent.TouchEnded ||
            event is HomeEvent.ColumnAtRestChanged ||
            event is HomeEvent.AppListOpenChanged
        if (!settleSignal) events += event
        when (event) {
            HomeEvent.CornerActionsRequested -> state = state.copy(cornerActionsOpen = true)

            HomeEvent.DastButtonChooserRequested -> state = state.copy(dastChooserOpen = true)

            HomeEvent.CornerActionsDismissed, HomeEvent.OpenAppListRequested ->
                state = state.copy(cornerActionsOpen = false)

            else -> Unit
        }
    }

    private fun show(button: DastButtonState?) {
        state = ready(button)
        events.clear()
        compose.setContent {
            DastLauncherTheme { HomeScreen(state, onEvent = ::record) }
        }
    }

    private fun button() = compose.onNodeWithTag(HomeTestTags.ACTION_BUTTON)

    @Test
    fun theButtonTurnedOffIsAbsent() {
        show(button = null)

        button().assertDoesNotExist()
    }

    @Test
    fun theDastLogoStillNamesAndRunsTheTapAction() {
        show(DastButtonState(tap = DastButtonAction.Calendar, showLogo = true))

        compose.onNodeWithContentDescription(string(R.string.home_dast_calendar)).assertIsDisplayed()
        button().performClick()

        assertTrue(events.isNotEmpty())
    }

    @Test
    fun aQuickActionsTapOpensTheSheetAndTheSheetShowsItsActions() {
        show(DastButtonState(tap = DastButtonAction.QuickActions))

        button().assertIsDisplayed().performClick()

        assertEquals(listOf(HomeEvent.CornerActionsRequested), events)
        assertTrue(state.cornerActionsOpen)
        compose.onNodeWithText(string(R.string.home_corner_actions)).assertIsDisplayed()
        compose.onNodeWithText(string(R.string.home_action_search)).assertIsDisplayed()
    }

    @Test
    fun aLongPressOpensTheChooserWithTheActionInUse() {
        show(DastButtonState(tap = DastButtonAction.Camera))

        button().performTouchInput { longClick() }

        assertEquals(listOf(HomeEvent.DastButtonChooserRequested), events)
        compose.onNodeWithTag(HomeTestTags.DAST_CHOOSER).assertIsDisplayed()
        compose.onNodeWithText(string(R.string.home_dast_chooser_current)).assertIsDisplayed()
    }

    @Test
    fun aLongPressShowsTheChooserBeforeUpAndUpDoesNotRunTheButtonAction() {
        show(DastButtonState(tap = DastButtonAction.Camera))
        compose.mainClock.autoAdvance = false

        button().performTouchInput { down(center) }
        compose.mainClock.advanceTimeBy(900)
        compose.mainClock.autoAdvance = true
        compose.waitForIdle()

        assertTrue(state.dastChooserOpen)
        compose.onNodeWithTag(HomeTestTags.DAST_CHOOSER).assertIsDisplayed()
        button().performTouchInput { up() }
        compose.waitForIdle()

        compose.onNodeWithTag(HomeTestTags.DAST_CHOOSER).assertIsDisplayed()
        assertEquals(listOf(HomeEvent.DastButtonChooserRequested), events)
    }
}
