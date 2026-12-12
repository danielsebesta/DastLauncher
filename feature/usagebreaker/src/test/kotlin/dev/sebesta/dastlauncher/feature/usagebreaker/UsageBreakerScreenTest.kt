package dev.sebesta.dastlauncher.feature.usagebreaker

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.feature.usagebreaker.logic.BreathPhase
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h720dp-xxhdpi")
class UsageBreakerScreenTest {
    @get:Rule
    val compose = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val events = mutableListOf<UsageBreakerEvent>()

    private fun state(canOpenAnyway: Boolean) = UsageBreakerUiState(
        appLabel = "News",
        remainingSeconds = 3,
        progress = 0.4f,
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

    @Test
    fun notNowReportsEvenWhileTheCountdownRuns() {
        show(canOpenAnyway = false)

        compose.onNodeWithText(context.getString(R.string.usagebreaker_not_now)).performClick()

        assertEquals(listOf(UsageBreakerEvent.NotNow), events)
    }
}
