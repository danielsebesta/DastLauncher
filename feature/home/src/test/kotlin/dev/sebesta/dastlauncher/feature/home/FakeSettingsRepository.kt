package dev.sebesta.dastlauncher.feature.home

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
import dev.sebesta.dastlauncher.data.settings.DastButtonSettings
import dev.sebesta.dastlauncher.data.settings.HomeRotation
import dev.sebesta.dastlauncher.data.settings.HomeSettings
import dev.sebesta.dastlauncher.data.settings.IconTweaks
import dev.sebesta.dastlauncher.data.settings.SettingsRepository
import dev.sebesta.dastlauncher.data.settings.SummarySchedule
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flowOf

internal class FakeSettingsRepository : SettingsRepository {
    val gesturesState = MutableStateFlow(GestureBindings.Defaults)

    val appearanceState = MutableStateFlow(AppearanceSettings())

    override val appearance: StateFlow<AppearanceSettings> = appearanceState
    val homeState = MutableStateFlow(HomeSettings())

    override val home: StateFlow<HomeSettings> = homeState
    override val gestures: StateFlow<GestureBindings> = gesturesState

    override suspend fun setTheme(theme: ThemeMode) = Unit

    override suspend fun setPitchBlack(on: Boolean) = Unit

    override suspend fun setWallpaperDim(percent: Int) = Unit

    override suspend fun setIconShape(shape: AppIconShape) = Unit

    override suspend fun setFont(font: LauncherFont) = Unit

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

    override val summarySchedule: Flow<SummarySchedule> = flowOf(SummarySchedule())

    override suspend fun setSummarySchedule(schedule: SummarySchedule) = Unit

    override suspend fun setFontSize(size: FontSize) = Unit

    override suspend fun setListDensity(density: ListDensity) = Unit

    override suspend fun setCustomFont(font: CustomFont?) = Unit

    override suspend fun setCustomFontActive(active: Boolean) = Unit

    override suspend fun setIconTweaks(tweaks: IconTweaks) = Unit

    override suspend fun setOriginalIcons(on: Boolean) = Unit

    override suspend fun setHideStatusBar(on: Boolean) = Unit

    override suspend fun setHomeRotation(rotation: HomeRotation) = Unit

    override suspend fun setRailLook(look: RailLook) = Unit

    override suspend fun setShowRailLettersOnHome(on: Boolean) = Unit
}
