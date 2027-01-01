package dev.sebesta.dastlauncher.data.icons

import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.core.designsystem.theme.LauncherFont
import dev.sebesta.dastlauncher.core.designsystem.theme.ThemeMode
import dev.sebesta.dastlauncher.core.gestures.GestureBindings
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.data.settings.AppearanceSettings
import dev.sebesta.dastlauncher.data.settings.HomeSettings
import dev.sebesta.dastlauncher.data.settings.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

internal class FakeSettingsRepository : SettingsRepository {
    private val appearanceState = MutableStateFlow(AppearanceSettings())

    override val appearance: StateFlow<AppearanceSettings> = appearanceState

    override suspend fun setOriginalIcons(on: Boolean) {
        appearanceState.value = appearanceState.value.copy(originalIcons = on)
    }
    override val home: Flow<HomeSettings> = MutableStateFlow(HomeSettings())
    override val gestures: Flow<GestureBindings> = MutableStateFlow(GestureBindings.Defaults)

    override suspend fun setTheme(theme: ThemeMode) = Unit

    override suspend fun setPitchBlack(on: Boolean) = Unit

    override suspend fun setWallpaperDim(percent: Int) = Unit

    override suspend fun setIconShape(shape: AppIconShape) = Unit

    override suspend fun setFont(font: LauncherFont) = Unit

    override suspend fun setThumbSide(side: ThumbSide) = Unit

    override suspend fun setShowFavouriteLabels(on: Boolean) = Unit

    override suspend fun setShowRail(on: Boolean) = Unit

    override suspend fun setTickPerLetter(on: Boolean) = Unit

    override suspend fun setUsageBasedHomeOrder(showSuggestions: Boolean, sortWithinSectionByUsage: Boolean) = Unit

    override suspend fun setGestures(bindings: GestureBindings) = Unit
}
