package dev.sebesta.dastlauncher.feature.settings

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.lifecycle.SavedStateHandle
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.testing.MainDispatcherRule
import dev.sebesta.dastlauncher.feature.settings.backup.fakes.FakeLauncherSettingsStore
import dev.sebesta.dastlauncher.feature.settings.fakes.FakeCustomFontStore
import dev.sebesta.dastlauncher.feature.settings.fakes.FakeGlancePreferences
import dev.sebesta.dastlauncher.feature.settings.fakes.FakeGlobalIconPackSettings
import dev.sebesta.dastlauncher.feature.settings.fakes.FakeHomeRoleRepository
import dev.sebesta.dastlauncher.feature.settings.fakes.FakeInstallSource
import dev.sebesta.dastlauncher.feature.settings.fakes.FakeLockServiceStatus
import dev.sebesta.dastlauncher.feature.settings.fakes.FakeNotificationAccess
import dev.sebesta.dastlauncher.feature.settings.fakes.FakeNotificationRules
import dev.sebesta.dastlauncher.feature.settings.fakes.FakeSearchOptionPreferences
import dev.sebesta.dastlauncher.feature.settings.fakes.FakeSettingsRepository
import dev.sebesta.dastlauncher.feature.settings.fakes.FakeWebEngineRepository
import dev.sebesta.dastlauncher.feature.settings.onboarding.ui.FakeAppIndexRepository
import dev.sebesta.dastlauncher.feature.settings.onboarding.ui.FakeLibraryStore
import dev.sebesta.dastlauncher.feature.settings.preview.SettingsPreviewTheme
import dev.sebesta.dastlauncher.feature.settings.search.ResourceSettingsStrings
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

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
            FakeSearchOptionPreferences(),
            FakeHomeRoleRepository(isHomeAppOnDevice = true),
            FakeAppIndexRepository(),
            FakeLockServiceStatus(),
            notificationAccess = FakeNotificationAccess(),
            installSource = FakeInstallSource(),
            launcherSettings = FakeLauncherSettingsStore(),
            appVersion = FakeAppVersionSource("0.1.0"),
            iconPackSettings = FakeGlobalIconPackSettings(),
            strings = ResourceSettingsStrings(ApplicationProvider.getApplicationContext()),
            glancePreferences = FakeGlancePreferences(),
            customFonts = FakeCustomFontStore(),
            savedState = SavedStateHandle(),
            deviceSdk = DeviceSdk { 0 },
            notificationRules = FakeNotificationRules(),
            library = FakeLibraryStore(),
        )
        composeRule.setContent {
            val state by viewModel.uiState.collectAsState()
            SettingsPreviewTheme { SettingsScreen(state = state, onEvent = viewModel::onEvent) }
        }
    }

    private fun openSection(title: String) {
        val row = SemanticsMatcher("is the row of $title") { node ->
            node.config.getOrNull(SemanticsProperties.Text)?.firstOrNull()?.text == title
        } and hasClickAction()
        composeRule.onNode(hasScrollToNodeAction()).performScrollToNode(row)
        composeRule.onNode(row).performClick()
    }

    @Test
    fun aGroupOpensFromTheRootAndBackReturnsToIt() {
        show()

        composeRule.onNodeWithText("Theme & wallpaper").performClick()
        composeRule.onNodeWithText("Icon size and spacing").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Wallpaper dim").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Back").performClick()

        composeRule.onNodeWithText("Icons").assertIsDisplayed()
    }

    @Test
    fun backFromAPageKeepsTheListWhereItWas() {
        show()

        openSection("About DastLauncher")
        composeRule.onNodeWithText("Version").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Back").performClick()

        composeRule.onNodeWithText("About DastLauncher").assertIsDisplayed()
        composeRule.onNodeWithText("Setup guide").assertIsDisplayed()
    }

    @Test
    fun theGroupsOpenOneAfterAnother() {
        show()

        openSection("Home screen")
        composeRule.onNodeWithText("Default home app").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Back").performClick()

        openSection("Search")
        composeRule.onNodeWithText("Web search engine").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Back").performClick()

        openSection("About DastLauncher")
        composeRule.onNodeWithText("Version").assertIsDisplayed()
    }

    @Test
    fun aSearchResultOpensItsPageAndBackReturnsToTheResults() {
        show()

        composeRule.onNode(hasSetTextAction()).performTextInput("handed")
        composeRule.onNodeWithText("Position").performClick()
        composeRule.onNodeWithText("Haptic feedback").assertExists()
        composeRule.onNodeWithContentDescription("Back").performClick()

        composeRule.onNodeWithText("Position").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Clear search").performClick()
        composeRule.onNodeWithText("Theme & wallpaper").assertIsDisplayed()
    }

    @Test
    fun aChoiceMadeOnAPageIsStoredAndShownAtOnce() {
        show()

        openSection("Alphabet rail")
        composeRule.onNode(hasText("Show alphabet rail") and hasClickAction()).performScrollTo().performClick()

        composeRule.waitForIdle()
        assertEquals(false, settings.home.value.showRail)
    }

    @Test
    fun theLockServiceDisclosureExplainsBeforeItOffersTheSystemPage() {
        show()

        openSection("Gestures")
        composeRule.onNodeWithText("Lock screen service").performScrollTo().performClick()

        composeRule.onNodeWithText("Allow DastLauncher to lock the screen?").assertIsDisplayed()
        composeRule.onNodeWithText("Not now").performClick()
        composeRule.onNodeWithText("Allow DastLauncher to lock the screen?").assertDoesNotExist()
    }

    @Test
    fun theNotificationAccessRowExplainsBeforeItOffersTheSystemPage() {
        show()

        openSection("Notifications")
        composeRule.onNodeWithText("Notification access").performClick()

        composeRule.onNodeWithText("Shows notification previews", substring = true).assertIsDisplayed()
        composeRule.onNodeWithText("Not now").performClick()
        composeRule.onNodeWithText("Shows notification previews", substring = true).assertDoesNotExist()
    }
}
