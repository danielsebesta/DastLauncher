package dev.sebesta.dastlauncher.feature.home.ui

import android.content.Context
import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.gestures.GestureAction
import dev.sebesta.dastlauncher.core.gestures.GestureBindings
import dev.sebesta.dastlauncher.feature.home.HomeEvent
import dev.sebesta.dastlauncher.feature.home.HomeScreen
import dev.sebesta.dastlauncher.feature.home.HomeUiState
import dev.sebesta.dastlauncher.feature.home.R
import dev.sebesta.dastlauncher.feature.home.data.PreviewData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h720dp-xxhdpi")
class HomeMenuTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val events = mutableListOf<HomeEvent>()
    private val context: Context = ApplicationProvider.getApplicationContext()

    private var state by mutableStateOf(
        HomeUiState.Ready(
            favouriteItems = PreviewData.favouriteItems,
            sections = PreviewData.homeSections,
        ),
    )

    private fun string(id: Int) = context.getString(id)

    private fun record(event: HomeEvent) {
        val settleSignal = event is HomeEvent.TouchEnded ||
            event is HomeEvent.ColumnAtRestChanged ||
            event is HomeEvent.AppListOpenChanged
        if (!settleSignal) events += event
        when (event) {
            HomeEvent.HomeMenuDismissed -> state = state.copy(homeMenuOpen = false)

            HomeEvent.OpenAppListRequested,
            HomeEvent.EditFavouritesRequested,
            -> state = state.copy(homeMenuOpen = false)

            else -> Unit
        }
    }

    private fun show(open: Boolean = false) {
        state = state.copy(homeMenuOpen = open)
        compose.setContent {
            DastLauncherTheme { HomeScreen(state, onEvent = ::record) }
        }
    }

    private fun longPressAt(position: Offset) {
        compose.onRoot().performTouchInput { down(position) }
        compose.mainClock.advanceTimeBy(LONG_PRESS_MILLIS)
        compose.onRoot().performTouchInput { up() }
        compose.waitForIdle()
    }

    @Test
    fun anEmptySpaceLongPressAtRestRequestsTheHomeMenu() {
        show()

        longPressAt(Offset(300f, BARE_WALLPAPER_Y))

        assertEquals(listOf(HomeEvent.HomeMenuRequested), events)
    }

    @Test
    fun theOpenMenuShowsTitleAndWidgets() {
        show(open = true)

        compose.onNodeWithText(string(R.string.home_menu_title)).assertIsDisplayed()
        compose.onNodeWithText(string(R.string.home_menu_widgets)).assertIsDisplayed()
        compose.onNodeWithText(string(R.string.home_action_add_widget)).assertDoesNotExist()
    }

    @Test
    fun theMenuOffersQuickSettingsOnceWhenSeveralGesturesUseIt() {
        state = state.copy(
            gestures = GestureBindings.AllNothing.copy(
                swipeDown = GestureAction.QuickSettings,
                homeWhileHome = GestureAction.QuickSettings,
            ),
        )
        show(open = true)

        compose.onNodeWithText(string(R.string.home_action_notifications)).assertDoesNotExist()
        compose.onNodeWithText(string(R.string.home_action_quick_settings)).performScrollTo().performClick()

        assertEquals(listOf(HomeEvent.HomeMenuDismissed, HomeEvent.QuickSettingsRequested), events)
    }

    @Test
    fun choosingWidgetsFromTheOpenMenuRequestsThePicker() {
        show(open = true)

        compose.onNodeWithText(string(R.string.home_menu_widgets)).performClick()

        assertEquals(
            listOf(HomeEvent.HomeMenuDismissed, HomeEvent.AddWidgetRequested),
            events,
        )
        assertTrue(!state.homeMenuOpen)
    }
}

private const val LONG_PRESS_MILLIS = 1_000L
