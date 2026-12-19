package dev.sebesta.dastlauncher.feature.settings

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import dev.sebesta.dastlauncher.core.designsystem.theme.ThemeMode
import dev.sebesta.dastlauncher.core.testing.MainDispatcherRule
import dev.sebesta.dastlauncher.data.settings.ThemePreset
import dev.sebesta.dastlauncher.feature.settings.backup.fakes.FakeLauncherSettingsStore
import dev.sebesta.dastlauncher.feature.settings.fakes.FakeCustomFontStore
import dev.sebesta.dastlauncher.feature.settings.fakes.FakeGlancePreferences
import dev.sebesta.dastlauncher.feature.settings.fakes.FakeGlobalIconPackSettings
import dev.sebesta.dastlauncher.feature.settings.fakes.FakeHomeRoleRepository
import dev.sebesta.dastlauncher.feature.settings.fakes.FakeInstallSource
import dev.sebesta.dastlauncher.feature.settings.fakes.FakeLockServiceStatus
import dev.sebesta.dastlauncher.feature.settings.fakes.FakeNotificationAccess
import dev.sebesta.dastlauncher.feature.settings.fakes.FakeSearchOptionPreferences
import dev.sebesta.dastlauncher.feature.settings.fakes.FakeSettingsRepository
import dev.sebesta.dastlauncher.feature.settings.fakes.FakeSettingsStrings
import dev.sebesta.dastlauncher.feature.settings.fakes.FakeWebEngineRepository
import dev.sebesta.dastlauncher.feature.settings.onboarding.ui.FakeAppIndexRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

/** The Themes page's apply -> reveal hand-off (parity C14). */
@OptIn(ExperimentalCoroutinesApi::class)
class SettingsThemeRevealTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val settings = FakeSettingsRepository()

    private fun viewModel() = SettingsViewModel(
        settings = settings,
        webEngines = FakeWebEngineRepository(),
        searchOptions = FakeSearchOptionPreferences(),
        homeRole = FakeHomeRoleRepository(isHomeAppOnDevice = true),
        appIndex = FakeAppIndexRepository(),
        lockStatus = FakeLockServiceStatus(),
        notificationAccess = FakeNotificationAccess(),
        installSource = FakeInstallSource(),
        launcherSettings = FakeLauncherSettingsStore(),
        appVersion = { "1.0" },
        iconPackSettings = FakeGlobalIconPackSettings(),
        strings = FakeSettingsStrings(),
        glancePreferences = FakeGlancePreferences(),
        customFonts = FakeCustomFontStore(),
        deviceSdk = DeviceSdk { 0 },
        savedState = SavedStateHandle(),
    )

    @Test
    fun applyingAPresetRequestsTheRevealAfterTheWrite() = runTest {
        val viewModel = viewModel()

        viewModel.uiState.test {
            awaitItem()
            viewModel.onEvent(SettingsEvent.ThemePresetSelected(ThemePreset.Midnight))

            // The request can lead the appearance flow by an emission or two; wait for the settled pair.
            var state = awaitItem()
            while (state.themeReveal == null || state.appearance != ThemePreset.Midnight.appearance) {
                state = awaitItem()
            }

            assertEquals(ThemePreset.Midnight, state.themeReveal?.preset)
            assertEquals(ThemeMode.PureBlack, state.appearance.theme)

            viewModel.onEvent(SettingsEvent.ThemeRevealFinished)
            state = awaitItem()
            while (state.themeReveal != null) state = awaitItem()
            assertNull(state.themeReveal)
        }
    }

    @Test
    fun eachApplyGetsItsOwnSequence() = runTest {
        val viewModel = viewModel()

        viewModel.uiState.test {
            awaitItem()
            viewModel.onEvent(SettingsEvent.ThemePresetSelected(ThemePreset.Calm))
            viewModel.onEvent(SettingsEvent.ThemeRevealFinished)
            viewModel.onEvent(SettingsEvent.ThemePresetSelected(ThemePreset.Calm))

            var first = awaitItem()
            while (first.themeReveal == null) first = awaitItem()
            val firstSequence = first.themeReveal?.sequence

            // The finish and the second apply can land in either order across emissions; find both requests.
            var second = awaitItem()
            while (second.themeReveal == null || second.themeReveal?.sequence == firstSequence) {
                second = awaitItem()
            }
            assertEquals(firstSequence?.plus(1), second.themeReveal?.sequence)
        }
    }
}
