package dev.sebesta.dastlauncher.feature.settings.hiddenapps

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import dev.sebesta.dastlauncher.core.model.HiddenLevel
import dev.sebesta.dastlauncher.feature.settings.preview.SettingsPreviewTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
internal class HiddenAppsScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val events = mutableListOf<HiddenAppsEvent>()

    private fun show(state: HiddenAppsUiState) {
        composeRule.setContent {
            SettingsPreviewTheme { HiddenAppsScreen(state = state, onEvent = { events += it }) }
        }
    }

    @Test
    fun oneTapShowsAnAppInTheListAgain() {
        show(HiddenAppsPreviewData.filled)

        composeRule.onNodeWithContentDescription("Show Banking in app list").performClick()

        val banking = HiddenAppsPreviewData.apps.first()
        assertEquals(listOf<HiddenAppsEvent>(HiddenAppsEvent.LevelChosen(banking, HiddenLevel.Shown)), events)
    }

    @Test
    fun eachRowSaysItsLevelAndProfile() {
        show(HiddenAppsPreviewData.filled)

        composeRule.onNodeWithText("Hidden from app list, found by search, work profile").assertExists()
        composeRule.onNodeWithText("Calculator").assertExists()
    }

    @Test
    fun tappingARowLetsTheLevelBeChanged() {
        show(HiddenAppsPreviewData.filled)

        composeRule.onNodeWithText("Calculator").performClick()
        composeRule.onNodeWithText("Hide everywhere").performClick()

        val calculator = HiddenAppsPreviewData.apps[1]
        assertEquals(listOf<HiddenAppsEvent>(HiddenAppsEvent.LevelChosen(calculator, HiddenLevel.Never)), events)
        composeRule.onNodeWithText("Hide everywhere").assertDoesNotExist()
    }

    @Test
    fun aChangeIsAnnouncedWithUndo() {
        val banking = HiddenAppsPreviewData.apps.first()
        val notice = HiddenAppsNotice(banking, HiddenLevel.Shown)
        show(HiddenAppsPreviewData.filled.copy(notice = notice))

        composeRule.onNodeWithText("Banking is back in the app list").assertExists()
        composeRule.onNodeWithText("Undo").performClick()
        composeRule.waitForIdle()

        assertEquals(listOf(HiddenAppsEvent.UndoRequested(notice), HiddenAppsEvent.NoticeShown), events)
    }

    @Test
    fun withNothingHiddenThePageSaysHowToHideAnApp() {
        show(HiddenAppsPreviewData.empty)

        composeRule.onNodeWithText("No hidden apps").assertExists()
    }
}
