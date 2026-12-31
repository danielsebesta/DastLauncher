package dev.sebesta.dastlauncher.feature.settings.modes

import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.filter
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.model.LauncherMode
import dev.sebesta.dastlauncher.core.model.ModeEntry
import dev.sebesta.dastlauncher.core.model.ProfileKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
internal class ModesIntroTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val opened = mutableListOf<LauncherMode>()

    @Test
    fun nextWalksThroughTheCardsAndStartsOver() {
        show(ModesUiState(nfcAvailable = true))
        val titles = listOf(OVERVIEW, "Fewer distractions", "Set a schedule", TAG)

        (titles + titles.first()).forEach { title ->
            composeRule.onNodeWithText(title).assertIsDisplayed()
            composeRule.onNodeWithText("Next").performScrollTo().performClick()
            composeRule.waitForIdle()
        }
    }

    @Test
    fun theDotsTellTalkBackWhichCardIsShownAndAnnounceTheNext() {
        show(ModesUiState(nfcAvailable = true))
        val dots = composeRule.onNode(hasContentDescription("Card 1 of 4"))
        dots.assert(SemanticsMatcher.expectValue(SemanticsProperties.LiveRegion, LiveRegionMode.Polite))

        composeRule.onNodeWithText("Next").performScrollTo().performClick()
        composeRule.waitForIdle()

        composeRule.onNode(hasContentDescription("Card 2 of 4")).assertExists()
    }

    @Test
    fun aPhoneWithoutNfcHasNoCardAboutTags() {
        show(ModesUiState(nfcAvailable = false))

        composeRule.onNodeWithText(OVERVIEW).assertIsDisplayed()
        composeRule.onNodeWithText(TAG).assertDoesNotExist()
    }

    @Test
    fun aStarterOpensTheEditorWithItsNameAndSchedule() {
        show(ModesUiState())

        composeRule.onNodeWithText("Work").performScrollTo().performClick()

        val draft = opened.single()
        assertEquals("Work", draft.name)
        assertEquals(setOf(1, 2, 3, 4, 5), draft.schedule?.days)
        assertEquals(9 * 60 to 17 * 60, draft.schedule?.let { it.startMinute to it.endMinute })
    }

    @Test
    fun detoxStartsWithTheDistractingAppsHidden() {
        val instagram = ModeEntry("com.instagram.android", "Main", ProfileKind.Personal)
        show(ModesUiState(), distracting = listOf(instagram))

        composeRule.onNodeWithText("Hides 1 app").assertExists()
        composeRule.onNodeWithText("Detox").performScrollTo().performClick()

        val draft = opened.single()
        assertEquals(listOf(instagram), draft.hidden)
        assertNull(draft.schedule)
    }

    @Test
    fun detoxStaysOnOfferNextToOtherModesUntilThereIsOne() {
        show(ModesUiState(modes = listOf(LauncherMode("work", "Work"))))
        composeRule.onNodeWithText("Detox").assertExists()
    }

    @Test
    fun aDetoxModeIsNotOfferedTwice() {
        show(ModesUiState(modes = listOf(LauncherMode("detox", "Detox"))))
        composeRule.onAllNodesWithText("Detox").filter(hasText("Manual only")).assertCountEquals(1)
        composeRule.onNodeWithText("Hides", substring = true).assertDoesNotExist()
    }

    @Test
    fun theIntroWaitsForTheStoredModes() {
        show(ModesUiState(isLoaded = false))
        composeRule.onNodeWithText(OVERVIEW).assertDoesNotExist()
    }

    @Test
    fun aSavedModeTakesThePlaceOfTheIntro() {
        show(ModesUiState(modes = listOf(LauncherMode("work", "Work"))))
        composeRule.onNodeWithText(OVERVIEW).assertDoesNotExist()
    }

    private fun show(state: ModesUiState, distracting: List<ModeEntry> = emptyList()) {
        composeRule.setContent {
            DastLauncherTheme {
                ModesSettingsContent(
                    state = state,
                    onAutomatic = {},
                    onPinMode = {},
                    onAddMode = {},
                    onEditMode = { opened += it },
                    distracting = distracting,
                )
            }
        }
    }

    private companion object {
        const val OVERVIEW = "How modes work"
        const val TAG = "Or with a tap"
    }
}
