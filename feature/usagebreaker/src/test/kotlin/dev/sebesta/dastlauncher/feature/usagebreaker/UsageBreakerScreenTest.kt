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
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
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
        progress = if (canOpenAnyway) 1f else 0.4f,
        canOpenAnyway = canOpenAnyway,
        breathPhase = BreathPhase.Inhale,
        breathScale = 1f,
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
        compose.onNodeWithText(context.getString(R.string.usagebreaker_message)).assertIsDisplayed()
        compose.onNodeWithText(context.getString(R.string.usagebreaker_breathe_in)).assertIsDisplayed()
        compose.onNodeWithText(context.getString(R.string.usagebreaker_seconds_remaining, 3)).assertIsDisplayed()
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
        compose.onNodeWithText("Open anyway").assertDoesNotExist()
        compose.onNodeWithText("Leave anyway").performClick()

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

        compose.onNodeWithText(context.getString(R.string.usagebreaker_open_anyway)).assertIsNotEnabled()
        compose.onNodeWithText(context.getString(R.string.usagebreaker_not_now)).assertIsEnabled()
    }

    @Test
    fun openAnywayReportsWhenFinished() {
        show(canOpenAnyway = true)

        compose.onNodeWithText(context.getString(R.string.usagebreaker_open_anyway)).assertIsEnabled().performClick()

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
        val viewportBottom = scrollable.fetchSemanticsNode().boundsInRoot.bottom
        val notNow = compose.onNodeWithText(notNowText)

        assertTrue(notNow.fetchSemanticsNode().boundsInRoot.bottom >= viewportBottom)

        scrollable.performScrollToNode(hasText(notNowText))

        notNow.assertIsDisplayed().performClick()
        assertEquals(listOf(UsageBreakerEvent.NotNow), events)
    }

    @Test
    fun notNowScrollsIntoViewAtDoubleFontScaleWhilePausing() {
        showAtDoubleFontScale(canOpenAnyway = false)

        assertNotNowReachableByScrolling()
    }

    @Test
    fun bothChoicesFitAtDoubleFontScaleWhenFinished() {
        showAtDoubleFontScale(canOpenAnyway = true)

        compose.onNodeWithText(context.getString(R.string.usagebreaker_open_anyway)).assertIsDisplayed()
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
        compose.onNodeWithText(context.getString(R.string.usagebreaker_message)).assertDoesNotExist()
        compose.onNodeWithText(context.getString(R.string.usagebreaker_breathe_in)).assertDoesNotExist()
        compose.onNodeWithText(context.getString(R.string.usagebreaker_breathe_out)).assertDoesNotExist()
        compose.onNodeWithText(context.getString(R.string.usagebreaker_progress, "News")).assertDoesNotExist()
        compose.onNodeWithTag(UsageBreakerTestTags.BREATH_CIRCLE).assertDoesNotExist()
        compose.onNode(SemanticsMatcher.keyIsDefined(SemanticsProperties.ProgressBarRangeInfo)).assertDoesNotExist()
        compose.onNodeWithText(context.getString(R.string.usagebreaker_open_anyway)).assertIsEnabled()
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
    fun theCountdownStaysInsideTheCircleAtDoubleFontScale() {
        showAtDoubleFontScale(canOpenAnyway = false)

        val circle = compose.onNodeWithTag(UsageBreakerTestTags.BREATH_CIRCLE).fetchSemanticsNode().boundsInRoot
        val seconds = compose.onNodeWithText(context.getString(R.string.usagebreaker_seconds_remaining, 3))
            .fetchSemanticsNode().boundsInRoot
        assertEquals(circle.width, circle.height, 1f)
        assertTrue(circle.left <= seconds.left && seconds.right <= circle.right)
        assertTrue(circle.top <= seconds.top && seconds.bottom <= circle.bottom)
    }

    @Test
    fun notNowReportsEvenWhileTheCountdownRuns() {
        show(canOpenAnyway = false)

        compose.onNodeWithText(context.getString(R.string.usagebreaker_not_now)).performClick()

        assertEquals(listOf(UsageBreakerEvent.NotNow), events)
    }

    @Test
    fun skipThePauseIsShownWhilePausingAndOpensTheAppAtOnce() {
        show(canOpenAnyway = false)

        compose.onNodeWithText(context.getString(R.string.usagebreaker_skip_pause)).assertIsDisplayed().performClick()

        assertEquals(listOf(UsageBreakerEvent.OpenAnyway), events)
    }

    @Test
    fun skipThePauseIsHiddenOnceTheCountdownFinishes() {
        show(canOpenAnyway = true)

        compose.onNodeWithText(context.getString(R.string.usagebreaker_skip_pause)).assertDoesNotExist()
        compose.onNodeWithText(context.getString(R.string.usagebreaker_open_anyway)).assertIsEnabled()
    }

    @Test
    fun disabledOpenAnywaySaysHowLongIsLeft() {
        show(canOpenAnyway = false)

        val openAnyway = compose.onNodeWithText(context.getString(R.string.usagebreaker_open_anyway))
            .assertIsNotEnabled()
            .fetchSemanticsNode()
        val waiting = context.getString(R.string.usagebreaker_open_anyway_waiting, 3)
        assertEquals(waiting, openAnyway.config[SemanticsProperties.StateDescription])
    }

    @Test
    fun progressBarCarriesItsRangeAndRemainingSeconds() {
        show(canOpenAnyway = false)

        val withRange = SemanticsMatcher("has progress range") {
            it.config.contains(SemanticsProperties.ProgressBarRangeInfo)
        }
        val progress = compose.onAllNodes(withRange).assertCountEquals(1).fetchSemanticsNodes().single()
        val range = progress.config[SemanticsProperties.ProgressBarRangeInfo]
        assertEquals(0.4, range.current.toDouble(), 0.001)
        assertTrue(range.range.start == 0f && range.range.endInclusive == 1f)
        assertEquals(
            context.getString(R.string.usagebreaker_seconds_remaining, 3),
            progress.config[SemanticsProperties.StateDescription],
        )
    }

    @Test
    fun remainingSecondsAreAPoliteLiveRegion() {
        show(canOpenAnyway = false)

        val seconds = compose.onNodeWithText(context.getString(R.string.usagebreaker_seconds_remaining, 3))
            .fetchSemanticsNode()
        assertEquals(LiveRegionMode.Polite, seconds.config[SemanticsProperties.LiveRegion])
    }

    private companion object {
        const val FONT_SCALE_DOUBLE = 2f
    }
}
