package dev.sebesta.dastlauncher.feature.home

import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.core.designsystem.theme.LauncherFont
import dev.sebesta.dastlauncher.core.designsystem.theme.ThemeMode
import dev.sebesta.dastlauncher.core.gestures.GestureBindings
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.data.settings.AccentSource
import dev.sebesta.dastlauncher.data.settings.AppearanceSettings
import dev.sebesta.dastlauncher.data.settings.DastButtonSettings
import dev.sebesta.dastlauncher.data.settings.HomeSettings
import dev.sebesta.dastlauncher.data.settings.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/** The stored settings in memory, for the home tests that follow the gesture bindings and the block offset. */
internal class FakeSettingsRepository : SettingsRepository {
    val gesturesState = MutableStateFlow(GestureBindings.Defaults)

    override val appearance: StateFlow<AppearanceSettings> = MutableStateFlow(AppearanceSettings())
    val homeState = MutableStateFlow(HomeSettings())

    override val home: StateFlow<HomeSettings> = homeState
    override val gestures: StateFlow<GestureBindings> = gesturesState

    override suspend fun setTheme(theme: ThemeMode) = Unit

    override suspend fun setAccent(accent: AccentSource) = Unit

    override suspend fun setPitchBlack(on: Boolean) = Unit

    override suspend fun setWallpaperDim(percent: Int) = Unit

    override suspend fun setIconShape(shape: AppIconShape) = Unit

    override suspend fun setFont(font: LauncherFont) = Unit

    override suspend fun setThemedIcons(on: Boolean) = Unit

    override suspend fun setThumbSide(side: ThumbSide) = Unit

    override suspend fun setHomeBlockOffset(offsetDp: Int) {
        homeState.value = homeState.value.copy(blockOffsetDp = offsetDp)
    }

    override suspend fun setShowFavouriteLabels(on: Boolean) = Unit

    override suspend fun setShowRail(on: Boolean) = Unit

    override suspend fun setTickPerLetter(on: Boolean) = Unit

    override suspend fun setPrivateSpaceHideWhenLocked(on: Boolean) {
        homeState.value = homeState.value.copy(privateSpaceHideWhenLocked = on)
    }

    override suspend fun setDastButton(button: DastButtonSettings) {
        homeState.value = homeState.value.copy(dastButton = button)
    }

    override suspend fun setGestures(bindings: GestureBindings) {
        gesturesState.value = bindings
    }

    override suspend fun setUsageBasedHomeOrder(showSuggestions: Boolean, sortWithinSectionByUsage: Boolean) = Unit
}
