package dev.sebesta.dastlauncher.feature.settings

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import dev.sebesta.dastlauncher.core.designsystem.theme.ColorSource
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.DefaultSeedColor
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.WallpaperHint
import dev.sebesta.dastlauncher.data.settings.ThemePreset
import dev.sebesta.dastlauncher.feature.settings.preview.SettingsPreviewData
import dev.sebesta.dastlauncher.feature.settings.ui.THEME_REVEAL_SWEEP_TAG
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

/** The theme-apply reveal on the Themes page (parity C14). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
internal class ThemeRevealTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val events = mutableListOf<SettingsEvent>()

    private fun show(state: SettingsUiState, reducedMotion: Boolean = false) {
        composeRule.setContent {
            DastLauncherTheme(
                darkTheme = false,
                colorSource = ColorSource.Seed(DefaultSeedColor),
                wallpaper = WallpaperHint.NoColors,
                reducedMotion = reducedMotion,
            ) {
                SettingsScreen(state = state, onEvent = { events += it })
            }
        }
    }

    private fun themesState(reveal: ThemeRevealRequest? = null) =
        SettingsPreviewData.themes.copy(themeReveal = reveal)

    private fun advanceUntilFinished() {
        repeat(MAX_REVEAL_FRAMES) {
            if (events.isNotEmpty()) return
            composeRule.mainClock.advanceTimeByFrame()
        }
    }

    @Test
    fun applyOnACardReportsThePreset() {
        show(themesState())

        composeRule.onNodeWithContentDescription("Apply Calm").performClick()

        assertEquals(listOf(SettingsEvent.ThemePresetSelected(ThemePreset.Calm)), events)
    }

    @Test
    fun theSweepRunsThenTheContentSettlesAndTheRevealFinishes() {
        composeRule.mainClock.autoAdvance = false
        show(themesState(ThemeRevealRequest(ThemePreset.Calm, sequence = 1)))

        composeRule.mainClock.advanceTimeByFrame()
        composeRule.mainClock.advanceTimeByFrame()
        composeRule.onNodeWithTag(THEME_REVEAL_SWEEP_TAG).assertExists()
        composeRule.onNodeWithContentDescription("Theme applied: Calm").assertExists()

        advanceUntilFinished()

        assertEquals(listOf(SettingsEvent.ThemeRevealFinished), events)
        composeRule.onNodeWithTag(THEME_REVEAL_SWEEP_TAG).assertDoesNotExist()
    }

    @Test
    fun reducedMotionSkipsTheSweepButStillAnnouncesAndFinishes() {
        composeRule.mainClock.autoAdvance = false
        show(themesState(ThemeRevealRequest(ThemePreset.Calm, sequence = 1)), reducedMotion = true)

        repeat(10) { composeRule.mainClock.advanceTimeByFrame() }

        composeRule.onNodeWithTag(THEME_REVEAL_SWEEP_TAG).assertDoesNotExist()
        composeRule.onNodeWithContentDescription("Theme applied: Calm").assertIsDisplayed()

        advanceUntilFinished()

        assertEquals(listOf(SettingsEvent.ThemeRevealFinished), events)
    }

    @Test
    fun noRequestMeansNoSweepAndNoAnnouncement() {
        show(themesState())

        composeRule.onNodeWithTag(THEME_REVEAL_SWEEP_TAG).assertDoesNotExist()
        composeRule.onNodeWithContentDescription("Theme applied: Calm").assertDoesNotExist()
        assertTrue(events.isEmpty())
    }

    private companion object {
        /** ~16 s of frames: far past the sweep and the fade even on a slow spring. */
        const val MAX_REVEAL_FRAMES = 1000
    }
}
