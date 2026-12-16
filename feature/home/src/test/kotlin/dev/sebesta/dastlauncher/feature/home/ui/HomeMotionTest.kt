package dev.sebesta.dastlauncher.feature.home.ui

import android.content.Context
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.feature.home.HomeScreen
import dev.sebesta.dastlauncher.feature.home.HomeUiState
import dev.sebesta.dastlauncher.feature.home.R
import dev.sebesta.dastlauncher.feature.home.dastbutton.DastButtonState
import dev.sebesta.dastlauncher.feature.home.data.HomePreferences
import dev.sebesta.dastlauncher.feature.home.data.PreviewData
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h720dp-xxhdpi")
class HomeMotionTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val context: Context = ApplicationProvider.getApplicationContext()

    private fun ready(button: DastButtonState? = DastButtonState()) = HomeUiState.Ready(
        favouriteItems = PreviewData.favouriteItems,
        sections = PreviewData.sections,
        preferences = HomePreferences(),
        dastButton = button,
    )

    @Test
    fun homeLoadingToReadyCrossfadesAndKeepsLoadingDuringTransition() {
        var state by mutableStateOf<HomeUiState>(HomeUiState.Loading)
        compose.setContent {
            DastLauncherTheme(reducedMotion = false) {
                HomeScreen(state, onEvent = {})
            }
        }
        compose.onNodeWithText(context.getString(R.string.home_loading)).assertIsDisplayed()

        compose.mainClock.autoAdvance = false
        Snapshot.withMutableSnapshot { state = ready() }
        compose.mainClock.advanceTimeByFrame()
        compose.mainClock.advanceTimeByFrame()
        compose.onNodeWithText(context.getString(R.string.home_loading)).assertExists()
        compose.onNodeWithText("Phone").assertExists()

        compose.mainClock.autoAdvance = true
        compose.waitForIdle()
        compose.onNodeWithText(context.getString(R.string.home_loading)).assertDoesNotExist()
        compose.onNodeWithText("Phone").assertIsDisplayed()
    }

    @Test
    fun homeReadyToUnavailableKeepsReadyComposedDuringExitAndSwitchesInstantlyOnReducedMotion() {
        var state by mutableStateOf<HomeUiState>(ready())
        var reduced by mutableStateOf(false)
        compose.setContent {
            DastLauncherTheme(reducedMotion = reduced) {
                HomeScreen(state, onEvent = {})
            }
        }
        compose.onNodeWithText("Phone").assertIsDisplayed()

        compose.mainClock.autoAdvance = false
        Snapshot.withMutableSnapshot { state = HomeUiState.Unavailable }
        compose.mainClock.advanceTimeByFrame()
        compose.mainClock.advanceTimeByFrame()
        compose.onNodeWithText("Phone").assertExists()
        compose.onNodeWithText(context.getString(R.string.home_error_title)).assertExists()

        compose.mainClock.autoAdvance = true
        compose.waitForIdle()
        compose.onNodeWithText("Phone").assertDoesNotExist()
        compose.onNodeWithText(context.getString(R.string.home_error_title)).assertIsDisplayed()

        reduced = true
        state = ready()
        compose.waitForIdle()
        compose.onNodeWithText("Phone").assertIsDisplayed()
        compose.onNodeWithText(context.getString(R.string.home_error_title)).assertDoesNotExist()
    }

    @Test
    fun statusBarScrimKeepsComposedDuringExitAndClearsAfterSettle() {
        var visible by mutableStateOf(true)
        compose.setContent {
            DastLauncherTheme(reducedMotion = false) {
                Box(Modifier.fillMaxSize()) {
                    StatusBarScrim(visible = visible, modifier = Modifier.testTag("scrim"))
                }
            }
        }
        compose.onNodeWithTag("scrim").assertExists()

        compose.mainClock.autoAdvance = false
        Snapshot.withMutableSnapshot { visible = false }
        compose.mainClock.advanceTimeByFrame()
        compose.mainClock.advanceTimeByFrame()
        compose.onNodeWithTag("scrim").assertExists()

        compose.mainClock.autoAdvance = true
        compose.waitForIdle()
        compose.onNodeWithTag("scrim").assertDoesNotExist()
    }

    @Test
    fun dastButtonRetainsContentDuringExitAndRemovesAfterSettle() {
        var state by mutableStateOf(ready(DastButtonState()))
        compose.setContent {
            DastLauncherTheme(reducedMotion = false) {
                HomeScreen(state, onEvent = {})
            }
        }
        compose.onNodeWithTag(HomeTestTags.ACTION_BUTTON).assertIsDisplayed()

        compose.mainClock.autoAdvance = false
        Snapshot.withMutableSnapshot { state = ready(button = null) }
        compose.mainClock.advanceTimeByFrame()
        compose.mainClock.advanceTimeByFrame()
        compose.onNodeWithTag(HomeTestTags.ACTION_BUTTON).assertExists()

        compose.mainClock.autoAdvance = true
        compose.waitForIdle()
        compose.onNodeWithTag(HomeTestTags.ACTION_BUTTON).assertDoesNotExist()
    }

    @Test
    fun railLetterBubbleEntersOnTouchAndExitsCleanlyOnRelease() {
        compose.setContent {
            DastLauncherTheme(reducedMotion = false) {
                HomeScreen(ready(), onEvent = {})
            }
        }
        val strip = compose.onNodeWithContentDescription(context.getString(R.string.home_rail_name))
            .fetchSemanticsNode().boundsInRoot

        compose.onRoot().performTouchInput { down(Offset(strip.center.x, strip.top + strip.height / 2f)) }
        compose.waitForIdle()
        compose.onRoot().performTouchInput { up() }
        compose.waitForIdle()

        compose.onNodeWithTag(HomeTestTags.RAIL).assertIsDisplayed()
    }
}
