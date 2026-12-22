package dev.sebesta.dastlauncher.feature.settings

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import dev.sebesta.dastlauncher.core.testing.MainDispatcherRule
import dev.sebesta.dastlauncher.data.icons.preset.IconSourcePreset
import dev.sebesta.dastlauncher.data.settings.UnknownAppIconFallback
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
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class IconPackPresetSettingsViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val settings = FakeSettingsRepository()
    private val iconPackSettings = FakeGlobalIconPackSettings()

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
        appVersion = FakeAppVersionSource("0.1.0"),
        iconPackSettings = iconPackSettings,
        strings = FakeSettingsStrings(),
        glancePreferences = FakeGlancePreferences(),
        customFonts = FakeCustomFontStore(),
        savedState = SavedStateHandle(),
    )

    @Test
    fun selectingMaterialYouClearsThePackAndTheSymbols() = runTest {
        iconPackSettings.select("org.example.themed")
        settings.setMaterialSymbolsDefault(true)
        val viewModel = viewModel()

        viewModel.uiState.test {
            awaitItem()
            viewModel.onEvent(SettingsEvent.IconSourcePresetSelected(IconSourcePreset.MaterialYou))
            advanceUntilIdle()
            cancelAndIgnoreRemainingEvents()
        }

        assertEquals(emptyList<String>(), iconPackSettings.selectedValue)
        assertFalse(settings.appearance.value.materialSymbolsDefault)
        val state = viewModel.uiState.value
        assertEquals(emptyList<String>(), state.selectedIconPacks)
        assertEquals(
            IconSourcePreset.MaterialYou,
            selectedIconSourcePreset(state.selectedIconPacks),
        )
    }

    @Test
    fun selectingMaterialSymbolsEnablesDistinctGlobalDefault() = runTest {
        iconPackSettings.select("org.example.basic")
        val viewModel = viewModel()

        viewModel.uiState.test {
            awaitItem()
            viewModel.onEvent(SettingsEvent.IconSourcePresetSelected(IconSourcePreset.MaterialSymbols))
            advanceUntilIdle()
            cancelAndIgnoreRemainingEvents()
        }

        assertEquals(emptyList<String>(), iconPackSettings.selectedValue)
        assertTrue(settings.appearance.value.materialSymbolsDefault)
        val state = viewModel.uiState.value
        assertEquals(
            IconSourcePreset.MaterialSymbols,
            selectedIconSourcePreset(
                state.selectedIconPacks,
                state.appearance.materialSymbolsDefault,
            ),
        )
    }

    @Test
    fun selectingRingFallbackUpdatesAppearance() = runTest {
        settings.setMaterialSymbolsDefault(true)
        val viewModel = viewModel()

        viewModel.uiState.test {
            awaitItem()
            viewModel.onEvent(SettingsEvent.UnknownAppIconFallbackSelected(UnknownAppIconFallback.Ring))
            advanceUntilIdle()
            cancelAndIgnoreRemainingEvents()
        }

        assertEquals(UnknownAppIconFallback.Ring, settings.appearance.value.unknownAppIconFallback)
        assertEquals(
            UnknownAppIconFallback.Ring,
            viewModel.uiState.value.appearance.unknownAppIconFallback,
        )
    }

    @Test
    fun selectingAnInstalledPackSelectsNoPreset() = runTest {
        val viewModel = viewModel()

        viewModel.uiState.test {
            awaitItem()
            viewModel.onEvent(SettingsEvent.IconPackSelected("org.example.basic"))
            advanceUntilIdle()
            cancelAndIgnoreRemainingEvents()
        }

        val state = viewModel.uiState.value
        assertEquals(listOf("org.example.basic"), state.selectedIconPacks)
        assertFalse(state.appearance.materialSymbolsDefault)
        assertNull(selectedIconSourcePreset(state.selectedIconPacks))
    }
}
