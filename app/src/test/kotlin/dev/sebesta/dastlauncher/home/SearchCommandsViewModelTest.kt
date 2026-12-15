package dev.sebesta.dastlauncher.home

import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.core.designsystem.theme.LauncherFont
import dev.sebesta.dastlauncher.core.designsystem.theme.ThemeMode
import dev.sebesta.dastlauncher.core.gestures.GestureBindings
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.core.testing.MainDispatcherRule
import dev.sebesta.dastlauncher.data.search.command.SearchCommand
import dev.sebesta.dastlauncher.data.settings.AccentSource
import dev.sebesta.dastlauncher.data.settings.AppearanceSettings
import dev.sebesta.dastlauncher.data.settings.HomeSettings
import dev.sebesta.dastlauncher.data.settings.SettingsRepository
import dev.sebesta.dastlauncher.data.settings.ThemePreset
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class SearchCommandsViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val settings = FakeSettingsRepository()
    private val viewModel = SearchCommandsViewModel(settings)

    @Test
    fun openSettingsRunsTheHostCallbackAndWritesNothing() = runTest {
        var opened = 0

        viewModel.onCommand(SearchCommand.OpenSettings) { opened++ }

        assertEquals(1, opened)
        assertEquals(emptyList<Boolean>(), settings.showRailWrites)
        assertEquals(emptyList<AppearanceSettings>(), settings.appearanceWrites)
    }

    @Test
    fun toggleRailFlipsTheStoredSwitch() = runTest {
        viewModel.onCommand(SearchCommand.ToggleRail) {}

        assertEquals(listOf(false), settings.showRailWrites)

        settings.home.value = HomeSettings(showRail = false)
        viewModel.onCommand(SearchCommand.ToggleRail) {}

        assertEquals(listOf(false, true), settings.showRailWrites)
    }

    @Test
    fun nextThemeStyleAppliesThePresetAfterTheCurrentOne() = runTest {
        settings.appearance.value = ThemePreset.Calm.appearance

        viewModel.onCommand(SearchCommand.NextThemeStyle) {}

        assertEquals(listOf(ThemePreset.Midnight.appearance), settings.appearanceWrites)
    }

    @Test
    fun nextThemeStyleWrapsAroundTheCatalogue() = runTest {
        settings.appearance.value = ThemePreset.Mono.appearance

        viewModel.onCommand(SearchCommand.NextThemeStyle) {}

        assertEquals(listOf(ThemePreset.Calm.appearance), settings.appearanceWrites)
    }

    @Test
    fun nextThemeStyleStartsAtTheFirstPresetForACustomLook() = runTest {
        settings.appearance.value = AppearanceSettings(theme = ThemeMode.Light)

        viewModel.onCommand(SearchCommand.NextThemeStyle) {}

        assertEquals(listOf(ThemePreset.Calm.appearance), settings.appearanceWrites)
    }

    private class FakeSettingsRepository : SettingsRepository {
        override val appearance = MutableStateFlow(AppearanceSettings())

        override val home = MutableStateFlow(HomeSettings())

        override val gestures: Flow<GestureBindings> = MutableStateFlow(GestureBindings.Defaults)

        val showRailWrites = mutableListOf<Boolean>()
        val appearanceWrites = mutableListOf<AppearanceSettings>()

        override suspend fun setTheme(theme: ThemeMode) = Unit

        override suspend fun setAccent(accent: AccentSource) = Unit

        override suspend fun setPitchBlack(on: Boolean) = Unit

        override suspend fun setWallpaperDim(percent: Int) = Unit

        override suspend fun setIconShape(shape: AppIconShape) = Unit

        override suspend fun setFont(font: LauncherFont) = Unit

        override suspend fun setThemedIcons(on: Boolean) = Unit

        override suspend fun setThumbSide(side: ThumbSide) = Unit

        override suspend fun setShowFavouriteLabels(on: Boolean) = Unit

        override suspend fun setShowRail(on: Boolean) {
            showRailWrites += on
        }

        override suspend fun setTickPerLetter(on: Boolean) = Unit

        override suspend fun setUsageBasedHomeOrder(showSuggestions: Boolean, sortWithinSectionByUsage: Boolean) =
            Unit

        override suspend fun setGestures(bindings: GestureBindings) = Unit

        override suspend fun setAppearance(next: AppearanceSettings) {
            appearanceWrites += next
        }
    }
}
