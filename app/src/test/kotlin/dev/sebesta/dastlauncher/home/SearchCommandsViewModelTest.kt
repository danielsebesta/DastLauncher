package dev.sebesta.dastlauncher.home

import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.core.designsystem.theme.FontSize
import dev.sebesta.dastlauncher.core.designsystem.theme.LauncherFont
import dev.sebesta.dastlauncher.core.designsystem.theme.ListDensity
import dev.sebesta.dastlauncher.core.designsystem.theme.ThemeMode
import dev.sebesta.dastlauncher.core.gestures.GestureBindings
import dev.sebesta.dastlauncher.core.model.RailLook
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.core.testing.MainDispatcherRule
import dev.sebesta.dastlauncher.data.search.command.SearchCommand
import dev.sebesta.dastlauncher.data.settings.AppearanceSettings
import dev.sebesta.dastlauncher.data.settings.CustomFont
import dev.sebesta.dastlauncher.data.settings.DastButtonSettings
import dev.sebesta.dastlauncher.data.settings.HomeRotation
import dev.sebesta.dastlauncher.data.settings.HomeSettings
import dev.sebesta.dastlauncher.data.settings.IconTweaks
import dev.sebesta.dastlauncher.data.settings.SettingsRepository
import dev.sebesta.dastlauncher.data.settings.SummarySchedule
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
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
    }

    @Test
    fun toggleRailFlipsTheStoredSwitch() = runTest {
        viewModel.onCommand(SearchCommand.ToggleRail) {}

        assertEquals(listOf(false), settings.showRailWrites)

        settings.home.value = HomeSettings(showRail = false)
        viewModel.onCommand(SearchCommand.ToggleRail) {}

        assertEquals(listOf(false, true), settings.showRailWrites)
    }

    private class FakeSettingsRepository : SettingsRepository {
        override val appearance = MutableStateFlow(AppearanceSettings())

        override val home = MutableStateFlow(HomeSettings())

        override val gestures: Flow<GestureBindings> = MutableStateFlow(GestureBindings.Defaults)

        val showRailWrites = mutableListOf<Boolean>()

        override suspend fun setTheme(theme: ThemeMode) = Unit

        override suspend fun setPitchBlack(on: Boolean) = Unit

        override suspend fun setWallpaperDim(percent: Int) = Unit

        override suspend fun setIconShape(shape: AppIconShape) = Unit

        override suspend fun setFont(font: LauncherFont) = Unit

        override suspend fun setThumbSide(side: ThumbSide) = Unit

        override suspend fun setShowFavouriteLabels(on: Boolean) = Unit

        override suspend fun setShowRail(on: Boolean) {
            showRailWrites += on
        }

        override suspend fun setTickPerLetter(on: Boolean) = Unit

        override suspend fun setUsageBasedHomeOrder(showSuggestions: Boolean, sortWithinSectionByUsage: Boolean) =
            Unit

        override suspend fun setGestures(bindings: GestureBindings) = Unit

        override val summarySchedule: Flow<SummarySchedule> = flowOf(SummarySchedule())

        override suspend fun setSummarySchedule(schedule: SummarySchedule) = Unit

        override suspend fun setFontSize(size: FontSize) = Unit

        override suspend fun setListDensity(density: ListDensity) = Unit

        override suspend fun setCustomFont(font: CustomFont?) = Unit

        override suspend fun setCustomFontActive(active: Boolean) = Unit

        override suspend fun setIconTweaks(tweaks: IconTweaks) = Unit

        override suspend fun setOriginalIcons(on: Boolean) = Unit

        override suspend fun setHomeBlockOffset(offsetDp: Int) = Unit

        override suspend fun setHideStatusBar(on: Boolean) = Unit

        override suspend fun setHomeRotation(rotation: HomeRotation) = Unit

        override suspend fun setDastButton(button: DastButtonSettings) = Unit

        override suspend fun setPrivateSpaceHideWhenLocked(on: Boolean) = Unit

        override suspend fun setRailLook(look: RailLook) = Unit

        override suspend fun setShowRailLettersOnHome(on: Boolean) = Unit
    }
}
