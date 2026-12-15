package dev.sebesta.dastlauncher.theme

import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.core.designsystem.theme.LauncherFont
import dev.sebesta.dastlauncher.core.designsystem.theme.ThemeMode
import dev.sebesta.dastlauncher.core.gestures.GestureBindings
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.core.testing.MainDispatcherRule
import dev.sebesta.dastlauncher.data.settings.AccentSource
import dev.sebesta.dastlauncher.data.settings.AppearanceSettings
import dev.sebesta.dastlauncher.data.settings.HomeSettings
import dev.sebesta.dastlauncher.data.settings.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class AppThemeViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val settings = FakeSettingsRepository()

    @Test
    fun theFontChoiceComesThroughTheAppearanceSettings() = runTest {
        val viewModel = AppThemeViewModel(settings)

        assertEquals(LauncherFont.Allo, viewModel.appearance.value.font)

        settings.appearance.value = AppearanceSettings(font = LauncherFont.System)

        assertEquals(LauncherFont.System, viewModel.appearance.value.font)
    }

    private class FakeSettingsRepository : SettingsRepository {
        override val appearance = MutableStateFlow(AppearanceSettings())

        override val home: Flow<HomeSettings> = MutableStateFlow(HomeSettings())

        override val gestures: Flow<GestureBindings> = MutableStateFlow(GestureBindings.Defaults)

        override suspend fun setTheme(theme: ThemeMode) = error(NOT_USED)

        override suspend fun setAccent(accent: AccentSource) = error(NOT_USED)

        override suspend fun setPitchBlack(on: Boolean) = error(NOT_USED)

        override suspend fun setWallpaperDim(percent: Int) = error(NOT_USED)

        override suspend fun setIconShape(shape: AppIconShape) = error(NOT_USED)

        override suspend fun setFont(font: LauncherFont) = error(NOT_USED)

        override suspend fun setThemedIcons(on: Boolean) = error(NOT_USED)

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
    }
}
