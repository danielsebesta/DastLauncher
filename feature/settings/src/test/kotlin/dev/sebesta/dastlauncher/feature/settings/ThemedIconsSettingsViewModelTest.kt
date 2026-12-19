package dev.sebesta.dastlauncher.feature.settings

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import dev.sebesta.dastlauncher.core.testing.MainDispatcherRule
import dev.sebesta.dastlauncher.data.settings.IconTweaks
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
import org.junit.Rule
import org.junit.Test

/** The themed-icons switch: the row writes at once and the stored value comes straight back in the read model. */
@OptIn(ExperimentalCoroutinesApi::class)
class ThemedIconsSettingsViewModelTest {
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
        appVersion = { "0.1.0" },
        iconPackSettings = FakeGlobalIconPackSettings(),
        strings = FakeSettingsStrings(),
        glancePreferences = FakeGlancePreferences(),
        customFonts = FakeCustomFontStore(),
        savedState = SavedStateHandle(),
    )

    @Test
    fun themedIconsAreOffUntilTheSwitchTurnsThemOn() = runTest {
        val viewModel = viewModel()
        viewModel.uiState.test {
            assertEquals(false, awaitItem().appearance.themedIcons)

            viewModel.onEvent(SettingsEvent.ThemedIconsChanged(on = true))

            assertEquals(true, awaitItem().appearance.themedIcons)
            assertEquals(true, settings.appearance.value.themedIcons)
        }
    }

    @Test
    fun theIconTweaksComeStraightBackInTheReadModel() = runTest {
        val viewModel = viewModel()
        val tweaks = IconTweaks(deriveGlyph = true, contrastPercent = 30, invert = true)
        viewModel.uiState.test {
            assertEquals(IconTweaks(), awaitItem().appearance.iconTweaks)

            viewModel.onEvent(SettingsEvent.IconTweaksChanged(tweaks))

            assertEquals(tweaks, awaitItem().appearance.iconTweaks)
        }
    }
}
