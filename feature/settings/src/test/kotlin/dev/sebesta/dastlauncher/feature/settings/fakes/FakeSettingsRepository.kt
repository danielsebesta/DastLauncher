package dev.sebesta.dastlauncher.feature.settings.fakes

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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class FakeSettingsRepository : SettingsRepository {
    private val appearanceState = MutableStateFlow(AppearanceSettings())
    private val homeState = MutableStateFlow(HomeSettings())
    private val gesturesState = MutableStateFlow(GestureBindings.Defaults)
    private val summaryScheduleState = MutableStateFlow(SummarySchedule())

    override val appearance: StateFlow<AppearanceSettings> = appearanceState
    override val home: StateFlow<HomeSettings> = homeState
    override val gestures: StateFlow<GestureBindings> = gesturesState
    override val summarySchedule: StateFlow<SummarySchedule> = summaryScheduleState

    override suspend fun setSummarySchedule(schedule: SummarySchedule) {
        summaryScheduleState.value = schedule.normalized()
    }

    override suspend fun setTheme(theme: ThemeMode) {
        appearanceState.value = appearanceState.value.copy(theme = theme)
    }

    override suspend fun setPitchBlack(on: Boolean) {
        appearanceState.value = appearanceState.value.copy(pitchBlack = on)
    }

    override suspend fun setWallpaperDim(percent: Int) {
        appearanceState.value = appearanceState.value.copy(homeDimPercent = percent)
    }

    override suspend fun setIconShape(shape: AppIconShape) {
        appearanceState.value = appearanceState.value.copy(iconShape = shape)
    }

    override suspend fun setFont(font: LauncherFont) {
        appearanceState.value = appearanceState.value.copy(font = font)
    }

    override suspend fun setListDensity(density: ListDensity) {
        appearanceState.value = appearanceState.value.copy(listDensity = density)
    }

    override suspend fun setFontSize(size: FontSize) {
        appearanceState.value = appearanceState.value.copy(fontSize = size)
    }

    override suspend fun setCustomFont(font: CustomFont?) {
        appearanceState.value = appearanceState.value.copy(customFont = font, importedFont = font)
    }

    override suspend fun setCustomFontActive(active: Boolean) {
        val appearance = appearanceState.value
        appearanceState.value = appearance.copy(customFont = appearance.importedFont?.takeIf { active })
    }

    override suspend fun setIconTweaks(tweaks: IconTweaks) {
        appearanceState.value = appearanceState.value.copy(iconTweaks = tweaks)
    }

    override suspend fun setOriginalIcons(on: Boolean) {
        appearanceState.value = appearanceState.value.copy(originalIcons = on)
    }

    override suspend fun setThumbSide(side: ThumbSide) {
        homeState.value = homeState.value.copy(thumbSide = side)
    }

    override suspend fun setHomeBlockOffset(offsetDp: Int) {
        homeState.value = homeState.value.copy(blockOffsetDp = offsetDp)
    }

    override suspend fun setHideStatusBar(on: Boolean) {
        homeState.value = homeState.value.copy(hideStatusBar = on)
    }

    override suspend fun setHomeRotation(rotation: HomeRotation) {
        homeState.value = homeState.value.copy(rotation = rotation)
    }

    override suspend fun setDastButton(button: DastButtonSettings) {
        homeState.value = homeState.value.copy(dastButton = button)
    }

    override suspend fun setPrivateSpaceHideWhenLocked(on: Boolean) {
        homeState.value = homeState.value.copy(privateSpaceHideWhenLocked = on)
    }

    override suspend fun setShowFavouriteLabels(on: Boolean) {
        homeState.value = homeState.value.copy(showFavouriteLabels = on)
    }

    override suspend fun setShowRail(on: Boolean) {
        homeState.value = homeState.value.copy(showRail = on)
    }

    override suspend fun setRailLook(look: RailLook) {
        homeState.value = homeState.value.copy(railLook = look)
    }

    override suspend fun setShowRailLettersOnHome(on: Boolean) {
        homeState.value = homeState.value.copy(showRailLettersOnHome = on)
    }

    override suspend fun setTickPerLetter(on: Boolean) {
        homeState.value = homeState.value.copy(tickPerLetter = on)
    }

    override suspend fun setUsageBasedHomeOrder(showSuggestions: Boolean, sortWithinSectionByUsage: Boolean) {
        homeState.value = homeState.value.copy(
            showSuggestions = showSuggestions,
            sortWithinSectionByUsage = sortWithinSectionByUsage,
        )
    }

    override suspend fun setGestures(bindings: GestureBindings) {
        gesturesState.value = bindings
    }
}
