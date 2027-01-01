package dev.sebesta.dastlauncher.theme

import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.core.designsystem.theme.FontSize
import dev.sebesta.dastlauncher.core.designsystem.theme.LauncherFont
import dev.sebesta.dastlauncher.core.designsystem.theme.ListDensity
import dev.sebesta.dastlauncher.core.designsystem.theme.ThemeMode
import dev.sebesta.dastlauncher.core.gestures.GestureBindings
import dev.sebesta.dastlauncher.core.model.LauncherMode
import dev.sebesta.dastlauncher.core.model.RailLook
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.core.testing.MainDispatcherRule
import dev.sebesta.dastlauncher.data.library.ActiveFocusMode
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
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class AppThemeViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val settings = FakeSettingsRepository()
    private val focus = FakeFocusMode()

    @Test
    fun theFontChoiceComesThroughTheAppearanceSettings() = runTest {
        val viewModel = AppThemeViewModel(settings, focus)

        assertEquals(LauncherFont.Allo, viewModel.appearance.value.font)

        settings.appearance.value = AppearanceSettings(font = LauncherFont.System)

        assertEquals(LauncherFont.System, viewModel.appearance.value.font)
    }

    @Test
    fun theMonochromeLookLastsAsLongAsItsMode() = runTest {
        val viewModel = AppThemeViewModel(settings, focus)
        assertFalse(viewModel.monochrome.value)

        focus.mode.value = LauncherMode("detox", "Detox", monochrome = true)
        assertTrue(viewModel.monochrome.value)

        focus.mode.value = LauncherMode("work", "Work")
        assertFalse(viewModel.monochrome.value)
    }

    private class FakeFocusMode : ActiveFocusMode {
        override val mode = MutableStateFlow<LauncherMode?>(null)

        override val tagModeId = MutableStateFlow<String?>(null)

        override fun endTagMode() = Unit
    }

    private class FakeSettingsRepository : SettingsRepository {
        override val appearance = MutableStateFlow(AppearanceSettings())

        override val home: Flow<HomeSettings> = MutableStateFlow(HomeSettings())

        override val gestures: Flow<GestureBindings> = MutableStateFlow(GestureBindings.Defaults)

        override suspend fun setTheme(theme: ThemeMode) = error(NOT_USED)

        override suspend fun setPitchBlack(on: Boolean) = error(NOT_USED)

        override suspend fun setWallpaperDim(percent: Int) = error(NOT_USED)

        override suspend fun setIconShape(shape: AppIconShape) = error(NOT_USED)

        override suspend fun setFont(font: LauncherFont) = error(NOT_USED)

        override suspend fun setThumbSide(side: ThumbSide) = error(NOT_USED)

        override suspend fun setShowFavouriteLabels(on: Boolean) = error(NOT_USED)

        override suspend fun setShowRail(on: Boolean) = error(NOT_USED)

        override suspend fun setTickPerLetter(on: Boolean) = error(NOT_USED)

        override suspend fun setUsageBasedHomeOrder(showSuggestions: Boolean, sortWithinSectionByUsage: Boolean) =
            error(NOT_USED)

        override suspend fun setGestures(bindings: GestureBindings) = error(NOT_USED)

        private companion object {
            const val NOT_USED: String = "Not used in this test"
        }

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
