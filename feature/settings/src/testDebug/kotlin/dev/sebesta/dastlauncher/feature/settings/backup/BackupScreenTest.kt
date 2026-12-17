package dev.sebesta.dastlauncher.feature.settings.backup

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import dev.sebesta.dastlauncher.data.backup.BackupSection
import dev.sebesta.dastlauncher.feature.settings.preview.SettingsPreviewTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

/**
 * The backup page against the strings a user reads: the two rows answer, the confirmation carries the file's own
 * words before anything is written, and a refusal names its reason and offers another file.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
internal class BackupScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val events = mutableListOf<BackupEvent>()

    private fun show(state: BackupUiState) {
        composeRule.setContent {
            SettingsPreviewTheme { BackupScreen(state = state, onEvent = { events += it }) }
        }
    }

    @Test
    fun theRowsAnswerWithTheirEvents() {
        show(BackupPreviewData.idle)

        composeRule.onNodeWithText("Backups are unencrypted unless you set a password.")
            .assertIsDisplayed()
        composeRule.onNodeWithText("Export backup").performClick()
        composeRule.onNodeWithText("Import backup").performClick()
        composeRule.onNodeWithText("Reset all settings").performClick()

        assertEquals(
            listOf(
                BackupEvent.ExportRequested,
                BackupEvent.ImportRequested,
                BackupEvent.ResetRequested,
            ),
            events,
        )
    }

    @Test
    fun anExportAnswersWithALineNamingTheFile() {
        show(BackupPreviewData.exported)

        composeRule.onNodeWithText("Backup saved to DastLauncher backup 2026-12-13.json").assertIsDisplayed()
    }

    @Test
    fun aBusyPageSaysWhatItIsDoing() {
        show(BackupPreviewData.reading)

        composeRule.onNodeWithText("Reading backup…").assertIsDisplayed()
    }

    @Test
    fun theConfirmationCarriesTheFileAndAnswersItsBoxes() {
        show(BackupPreviewData.confirm)

        composeRule.onNodeWithText("Replace selected sections?").assertIsDisplayed()
        composeRule.onNodeWithText("Theme: Dark").assertIsDisplayed()
        composeRule.onNodeWithText("Wallpaper dim: 30%").assertIsDisplayed()
        composeRule.onNodeWithText("Some settings from a newer version will be skipped").assertIsDisplayed()
        composeRule.onNodeWithText("Some apps may still be installing. You can import again later.")
            .assertIsDisplayed()
        composeRule.onNodeWithText("Not restored: Icons").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("2 apps not installed", substring = true).performScrollTo()
            .assertIsDisplayed()
        composeRule.onNodeWithText("1 icon pack not installed", substring = true).performScrollTo()
            .assertIsDisplayed()
        composeRule.onNodeWithText("3 items skipped").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithText("Usage history").performScrollTo().performClick()
        composeRule.onNodeWithText("Replace").performClick()
        composeRule.onNodeWithText("Cancel").performClick()

        assertEquals(
            listOf(
                BackupEvent.SectionToggled(BackupSection.USAGE_HISTORY),
                BackupEvent.RestoreConfirmed,
                BackupEvent.RestoreCancelled,
            ),
            events,
        )
    }

    @Test
    fun aRefusalNamesItsReasonAndOffersAnotherFile() {
        show(BackupPreviewData.refused)

        composeRule.onNodeWithText("Couldn't restore").assertIsDisplayed()
        composeRule.onNodeWithText("Not a DastLauncher backup.").assertIsDisplayed()

        composeRule.onNodeWithText("Choose another file").performClick()
        composeRule.onNodeWithText("Close").performClick()

        assertEquals(
            listOf(BackupEvent.ChooseAnotherFileRequested, BackupEvent.Dismissed),
            events,
        )
    }

    @Test
    fun theReportNamesWhatWasWrittenAndSkipped() {
        show(BackupPreviewData.done)

        composeRule.onNodeWithText("Restored").assertIsDisplayed()
        composeRule.onNodeWithText("Settings · 12 changes").assertIsDisplayed()
        composeRule.onNodeWithText("com.example.maps · app not installed").assertIsDisplayed()
        composeRule.onNodeWithText("Search button enabled so Settings stays reachable")
            .assertIsDisplayed()

        composeRule.onNodeWithText("Close").performClick()

        assertEquals(listOf(BackupEvent.Dismissed), events)
    }
}
