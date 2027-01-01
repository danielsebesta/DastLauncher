package dev.sebesta.dastlauncher.feature.usagebreaker

import android.content.Context
import androidx.activity.ComponentActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isEnabled
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.unit.Density
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.designsystem.systembars.LocalSystemBarIconsHost
import dev.sebesta.dastlauncher.core.designsystem.systembars.RequestSystemBarBackdrop
import dev.sebesta.dastlauncher.core.designsystem.systembars.SystemBarBackdrop
import dev.sebesta.dastlauncher.core.designsystem.systembars.SystemBarIcons
import dev.sebesta.dastlauncher.core.designsystem.systembars.SystemBarIconsHost
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.feature.usagebreaker.logic.BreathPhase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h720dp-xxhdpi")
class UsageBreakerScreenTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val events = mutableListOf<UsageBreakerEvent>()

    private fun state(canOpenAnyway: Boolean) = UsageBreakerUiState(
        appLabel = "News",
        remainingSeconds = if (canOpenAnyway) 0 else 3,
        isFinished = canOpenAnyway,
        breathPhase = BreathPhase.Inhale,
    )

    private fun show(canOpenAnyway: Boolean) {
        compose.setContent {
            DastLauncherTheme {
                UsageBreakerScreen(state(canOpenAnyway), onEvent = { events += it })
            }
        }
    }

    @Test
    fun showsTheAppThePauseAndTheBreathingGuide() {
        show(canOpenAnyway = false)

        compose.onNodeWithText(context.getString(R.string.usagebreaker_title, "News")).assertIsDisplayed()
        compose.onNodeWithText(context.getString(R.string.usagebreaker_breathe_in)).assertIsDisplayed()
        compose.onNodeWithTag(UsageBreakerTestTags.BLOOM).assertIsDisplayed()
    }

    @Test
    fun leavingAModeSpeaksAboutTheModeAndNotAboutAnApp() {
        compose.setContent {
            DastLauncherTheme {
                UsageBreakerScreen(
                    state(canOpenAnyway = true).copy(appLabel = "Detox", reason = PauseReason.LeaveMode),
                    onEvent = { events += it },
                )
            }
        }

        compose.onNodeWithText("You can leave Detox mode now").assertIsDisplayed()
        compose.onNodeWithText("Open app").assertDoesNotExist()
        compose.onNodeWithText("Leave mode").performClick()

        assertEquals(listOf<UsageBreakerEvent>(UsageBreakerEvent.OpenAnyway), events)
    }

    @Test
    fun theSystemBarIconsReadOnThePageAndNotOnTheWallpaperUnderIt() {
        val bars = SystemBarIconsHost()
        var darkTheme by mutableStateOf(false)
        compose.setContent {
            DastLauncherTheme(darkTheme = darkTheme) {
                CompositionLocalProvider(LocalSystemBarIconsHost provides bars) {
                    RequestSystemBarBackdrop(SystemBarBackdrop.overSurface(Color.Gray))
                    UsageBreakerPause(appLabel = "News", onEvent = {})
                }
            }
        }

        compose.runOnIdle { assertEquals(SystemBarIcons.forTheme(darkTheme = false), bars.current) }

        darkTheme = true
        compose.runOnIdle { assertEquals(SystemBarIcons.forTheme(darkTheme = true), bars.current) }
    }

    @Test
    fun openAnywayStaysDisabledUntilTheCountdownFinishes() {
        show(canOpenAnyway = false)

        compose.onNodeWithText(context.getString(R.string.usagebreaker_open)).assertIsNotEnabled()
        compose.onNodeWithText(context.getString(R.string.usagebreaker_not_now)).assertIsEnabled()
    }

    @Test
    fun openAnywayReportsWhenFinished() {
        show(canOpenAnyway = true)

        compose.onNodeWithText(context.getString(R.string.usagebreaker_open)).assertIsEnabled().performClick()

        assertEquals(listOf(UsageBreakerEvent.OpenAnyway), events)
    }

    private fun showAtDoubleFontScale(canOpenAnyway: Boolean) {
        compose.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(density.density, fontScale = FONT_SCALE_DOUBLE),
            ) {
                DastLauncherTheme {
                    UsageBreakerScreen(state(canOpenAnyway), onEvent = { events += it })
                }
            }
        }
    }

    private fun assertNotNowReachableByScrolling() {
        val notNowText = context.getString(R.string.usagebreaker_not_now)
        val scrollable = compose.onNode(hasScrollAction())
        val notNow = compose.onNodeWithText(notNowText)

        notNow.assertIsNotDisplayed()

        scrollable.performScrollToNode(hasText(notNowText))

        notNow.assertIsDisplayed().performClick()
        assertEquals(listOf(UsageBreakerEvent.NotNow), events)
    }

    @Test
    @Config(qualifiers = "w320dp-h480dp-xxhdpi")
    fun notNowScrollsIntoViewAtDoubleFontScaleWhilePausing() {
        showAtDoubleFontScale(canOpenAnyway = false)

        assertNotNowReachableByScrolling()
    }

    @Test
    fun bothChoicesFitAtDoubleFontScaleWhenFinished() {
        showAtDoubleFontScale(canOpenAnyway = true)

        compose.onNodeWithText(context.getString(R.string.usagebreaker_open)).assertIsDisplayed()
        compose.onNodeWithText(context.getString(R.string.usagebreaker_not_now)).assertIsDisplayed().performClick()
        assertEquals(listOf(UsageBreakerEvent.NotNow), events)
    }

    @Test
    fun finishingReplacesTheCountdownWithOnePoliteAnnouncementAndWaitsForAChoice() {
        var finished by mutableStateOf(false)
        compose.setContent {
            DastLauncherTheme {
                UsageBreakerScreen(state(finished), onEvent = events::add)
            }
        }
        compose.onNodeWithText(context.getString(R.string.usagebreaker_breathe_in)).assertIsDisplayed()
        finished = true

        val polite = SemanticsMatcher.expectValue(SemanticsProperties.LiveRegion, LiveRegionMode.Polite)
        val message = context.getString(R.string.usagebreaker_finished, "News")
        compose.onAllNodes(polite).assertCountEquals(1)
        compose.onNode(polite and hasText(message)).assertIsDisplayed()
        compose.onNodeWithText(context.getString(R.string.usagebreaker_breathe_in)).assertDoesNotExist()
        compose.onNodeWithText(context.getString(R.string.usagebreaker_breathe_out)).assertDoesNotExist()
        compose.onNodeWithText(context.getString(R.string.usagebreaker_open)).assertIsEnabled()
        assertTrue(events.isEmpty())
    }

    @Test
    fun systemBackIsNotNowWhilePausingAndWhenFinished() {
        show(canOpenAnyway = false)
        compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
        compose.waitForIdle()

        assertEquals(listOf(UsageBreakerEvent.NotNow), events)
    }

    @Test
    fun notNowReportsEvenWhileTheCountdownRuns() {
        show(canOpenAnyway = false)

        compose.onNodeWithText(context.getString(R.string.usagebreaker_not_now)).performClick()

        assertEquals(listOf(UsageBreakerEvent.NotNow), events)
    }

    @Test
    fun disabledOpenAnywaySaysHowLongIsLeft() {
        show(canOpenAnyway = false)

        val openAnyway = compose.onNodeWithText(context.getString(R.string.usagebreaker_open))
            .assertIsNotEnabled()
            .fetchSemanticsNode()
        val waiting = context.getString(R.string.usagebreaker_waiting, 3)
        assertEquals(waiting, openAnyway.config[SemanticsProperties.StateDescription])
    }

    @Test
    fun onlyWaitingOrStayingIsPossibleWhilePausing() {
        show(canOpenAnyway = false)

        compose.onAllNodes(hasClickAction() and isEnabled()).assertCountEquals(1)
        compose.onNode(hasClickAction() and isEnabled()).performClick()

        assertEquals(listOf(UsageBreakerEvent.NotNow), events)
    }

    @Test
    fun theBreathingGuideIsAPoliteLiveRegion() {
        show(canOpenAnyway = false)

        val guide = compose.onNodeWithText(context.getString(R.string.usagebreaker_breathe_in)).fetchSemanticsNode()
        assertEquals(LiveRegionMode.Polite, guide.config[SemanticsProperties.LiveRegion])
    }

    private companion object {
        const val FONT_SCALE_DOUBLE = 2f
    }
}
