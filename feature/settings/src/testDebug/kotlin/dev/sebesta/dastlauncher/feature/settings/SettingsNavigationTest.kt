package dev.sebesta.dastlauncher.feature.settings

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.testing.MainDispatcherRule
import dev.sebesta.dastlauncher.feature.settings.fakes.FakeGlobalIconPackSettings
import dev.sebesta.dastlauncher.feature.settings.fakes.FakeHomeRoleRepository
import dev.sebesta.dastlauncher.feature.settings.fakes.FakeLockServiceStatus
import dev.sebesta.dastlauncher.feature.settings.fakes.FakeSettingsRepository
import dev.sebesta.dastlauncher.feature.settings.fakes.FakeWebEngineRepository
import dev.sebesta.dastlauncher.feature.settings.onboarding.ui.FakeAppIndexRepository
import dev.sebesta.dastlauncher.feature.settings.preview.SettingsPreviewTheme
import dev.sebesta.dastlauncher.feature.settings.search.ResourceSettingsStrings
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

/** The root, a group and the way back, driven by the real view model over in-memory settings. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
internal class SettingsNavigationTest {
    private val mainDispatcherRule = MainDispatcherRule()
    private val composeRule = createComposeRule()

    @get:Rule
    val rules: RuleChain = RuleChain.outerRule(mainDispatcherRule).around(composeRule)

    private val settings = FakeSettingsRepository()

    private fun show() {
        val viewModel = SettingsViewModel(
            settings,
            FakeWebEngineRepository(),
            FakeHomeRoleRepository(isHomeAppOnDevice = true),
            FakeAppIndexRepository(),
            FakeLockServiceStatus(),
            appVersion = AppVersionSource { "0.1.0" },
            iconPackSettings = FakeGlobalIconPackSettings(),
            strings = ResourceSettingsStrings(ApplicationProvider.getApplicationContext()),
        )
        composeRule.setContent {
            val state by viewModel.uiState.collectAsState()
            SettingsPreviewTheme { SettingsScreen(state = state, onEvent = viewModel::onEvent) }
        }
    }

    @Test
    fun aGroupOpensFromTheRootAndBackReturnsToIt() {
        show()

        composeRule.onNodeWithText("Appearance").performClick()
        composeRule.onNodeWithText("Wallpaper dim").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Back").performClick()

        composeRule.onNodeWithText("Home").assertIsDisplayed()
    }

    @Test
    fun theGroupsOpenOneAfterAnother() {
        show()

        composeRule.onNodeWithText("Home").performClick()
        composeRule.onNodeWithText("Thumb side").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Back").performClick()

        composeRule.onNodeWithText("Search").performClick()
        composeRule.onNodeWithText("Web search engine").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Back").performClick()

        composeRule.onNode(hasScrollToNodeAction()).performScrollToNode(hasText("About"))
        composeRule.onNodeWithText("About").performClick()
        composeRule.onNodeWithText("Version").assertIsDisplayed()
    }

    @Test
    fun aSearchResultOpensItsPageAndBackReturnsToTheResults() {
        show()

        composeRule.onNode(hasSetTextAction()).performTextInput("thumb")
        composeRule.onNodeWithText("Thumb side").performClick()
        composeRule.onNodeWithText("Show the rail").assertExists()
        composeRule.onNodeWithContentDescription("Back").performClick()

        composeRule.onNodeWithText("Thumb side").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Clear search").performClick()
        composeRule.onNodeWithText("Appearance").assertIsDisplayed()
    }

    @Test
    fun aChoiceMadeOnAPageIsStoredAndShownAtOnce() {
        show()

        composeRule.onNodeWithText("Home").performClick()
        composeRule.onNodeWithText("Show the rail").performClick()

        composeRule.waitForIdle()
        assertEquals(false, settings.home.value.showRail)
    }
}
