package dev.sebesta.dastlauncher.feature.home.data

import dev.sebesta.dastlauncher.core.datastore.HomeSettingsStore
import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.core.designsystem.theme.FontSize
import dev.sebesta.dastlauncher.core.designsystem.theme.LauncherFont
import dev.sebesta.dastlauncher.core.designsystem.theme.ListDensity
import dev.sebesta.dastlauncher.core.designsystem.theme.ThemeMode
import dev.sebesta.dastlauncher.core.gestures.GestureBindings
import dev.sebesta.dastlauncher.core.model.RailLook
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.data.settings.AppearanceSettings
import dev.sebesta.dastlauncher.data.settings.CustomFont
import dev.sebesta.dastlauncher.data.settings.DastButtonAction
import dev.sebesta.dastlauncher.data.settings.DastButtonSettings
import dev.sebesta.dastlauncher.data.settings.HomeRotation
import dev.sebesta.dastlauncher.data.settings.HomeSettings
import dev.sebesta.dastlauncher.data.settings.IconTweaks
import dev.sebesta.dastlauncher.data.settings.SettingsRepository
import dev.sebesta.dastlauncher.data.settings.SummarySchedule
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import dev.sebesta.dastlauncher.core.datastore.HomeSettings as StoredHomeSettings

class StoredHomePreferencesSourceTest {
    @Test
    fun homeReadsTheStoredHomeAndDimSettings() = runTest {
        val source = StoredHomePreferencesSource(
            FixedHomeSettingsStore(
                StoredHomeSettings(
                    showAlphabetOnHome = true,
                    homeDimPercent = 40,
                ),
            ),
            FixedSettings(
                appearance = AppearanceSettings(),
                home = HomeSettings(
                    thumbSide = ThumbSide.Left,
                    showFavouriteLabels = false,
                    showRail = false,
                    tickPerLetter = false,
                    showSuggestions = false,
                    sortWithinSectionByUsage = true,
                    dastButton = DastButtonSettings(tap = DastButtonAction.Camera, swipeUp = DastButtonAction.Search),
                ),
            ),
        )

        assertEquals(
            HomePreferences(
                thumbSide = ThumbSide.Left,
                tickPerLetter = false,
                showAlphabetOnHome = true,
                homeDimPercent = 40,
                dastButton = DastButtonSettings(tap = DastButtonAction.Camera, swipeUp = DastButtonAction.Search),
                showRail = false,
                showFavouriteLabels = false,
                showSuggestions = false,
                sortWithinSectionByUsage = true,
            ),
            source.preferences.first(),
        )
    }

    @Test
    fun theHiddenStatusBarSwitchReachesThePreferencesAsAnInvisibleBar() = runTest {
        val source = StoredHomePreferencesSource(
            FixedHomeSettingsStore(StoredHomeSettings()),
            FixedSettings(
                appearance = AppearanceSettings(),
                home = HomeSettings(hideStatusBar = true),
            ),
        )

        assertEquals(false, source.preferences.first().statusBarVisible)
    }

    @Test
    fun theDastButtonReachesThePreferences() = runTest {
        val button = DastButtonSettings(enabled = false, tap = DastButtonAction.QuickActions)
        val source = StoredHomePreferencesSource(
            FixedHomeSettingsStore(StoredHomeSettings()),
            FixedSettings(
                appearance = AppearanceSettings(),
                home = HomeSettings(dastButton = button),
            ),
        )

        assertEquals(button, source.preferences.first().dastButton)
    }

    @Test
    fun thePrivateSpaceHideSwitchReachesThePreferences() = runTest {
        val source = StoredHomePreferencesSource(
            FixedHomeSettingsStore(StoredHomeSettings()),
            FixedSettings(
                appearance = AppearanceSettings(),
                home = HomeSettings(privateSpaceHideWhenLocked = true),
            ),
        )

        assertEquals(true, source.preferences.first().privateSpaceHideWhenLocked)
    }

    @Test
    fun aHiddenRailTakesNoWidthFromTheColumn() {
        assertEquals(0, HomePreferences(showRail = false).railWidthDp)
        assertEquals(HomePreferences.DEFAULT_STRIP_WIDTH_DP, HomePreferences().railWidthDp)
    }

    private class FixedHomeSettingsStore(settings: StoredHomeSettings) : HomeSettingsStore {
        override val settings: Flow<StoredHomeSettings> = flowOf(settings)

        override suspend fun setShowAlphabetOnHome(show: Boolean) = error("Not written in this test")

        override suspend fun setHomeDimPercent(percent: Int) = error("Not written in this test")
    }

    private class FixedSettings(
        appearance: AppearanceSettings,
        home: HomeSettings,
    ) : SettingsRepository {
        override val appearance: Flow<AppearanceSettings> = flowOf(appearance)
        override val home: Flow<HomeSettings> = flowOf(home)
        override val gestures: Flow<GestureBindings> = flowOf(GestureBindings.Defaults)

        override suspend fun setTheme(theme: ThemeMode) = error("Not written in this test")

        override suspend fun setPitchBlack(on: Boolean) = error("Not written in this test")

        override suspend fun setWallpaperDim(percent: Int) = error("Not written in this test")

        override suspend fun setIconShape(shape: AppIconShape) = error("Not written in this test")

        override suspend fun setFont(font: LauncherFont) = error("Not written in this test")

        override suspend fun setThumbSide(side: ThumbSide) = error("Not written in this test")

        override suspend fun setShowFavouriteLabels(on: Boolean) = error("Not written in this test")

        override suspend fun setShowRail(on: Boolean) = error("Not written in this test")

        override suspend fun setTickPerLetter(on: Boolean) = error("Not written in this test")

        override suspend fun setUsageBasedHomeOrder(
            showSuggestions: Boolean,
            sortWithinSectionByUsage: Boolean,
        ) = error("Not written in this test")

        override suspend fun setGestures(bindings: GestureBindings) = error("Not written in this test")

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
