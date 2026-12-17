package dev.sebesta.dastlauncher.feature.settings.fakes

import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.core.designsystem.theme.FontSize
import dev.sebesta.dastlauncher.core.designsystem.theme.LauncherFont
import dev.sebesta.dastlauncher.core.designsystem.theme.ThemeMode
import dev.sebesta.dastlauncher.core.gestures.GestureBindings
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.data.settings.AccentSource
import dev.sebesta.dastlauncher.data.settings.AppearanceSettings
import dev.sebesta.dastlauncher.data.settings.DastButtonSettings
import dev.sebesta.dastlauncher.data.settings.HomeRotation
import dev.sebesta.dastlauncher.data.settings.HomeSettings
import dev.sebesta.dastlauncher.data.settings.IconTweaks
import dev.sebesta.dastlauncher.data.settings.SettingsRepository
import dev.sebesta.dastlauncher.data.settings.SummarySchedule
import dev.sebesta.dastlauncher.data.settings.UnknownAppIconFallback
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/** Holds the settings in memory and answers each write at once, like the stored values do. */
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

    override suspend fun setAccent(accent: AccentSource) {
        appearanceState.value = appearanceState.value.copy(accent = accent)
    }

    override suspend fun setPitchBlack(on: Boolean) {
        val theme = when {
            on -> ThemeMode.PureBlack
            appearanceState.value.theme == ThemeMode.PureBlack -> ThemeMode.Dark
            else -> appearanceState.value.theme
        }
        appearanceState.value = appearanceState.value.copy(theme = theme)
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

    override suspend fun setFontSize(size: FontSize) {
        appearanceState.value = appearanceState.value.copy(fontSize = size)
    }

    override suspend fun setThemedIcons(on: Boolean) {
        appearanceState.value = appearanceState.value.copy(themedIcons = on)
    }

    override suspend fun setIconTweaks(tweaks: IconTweaks) {
        appearanceState.value = appearanceState.value.copy(iconTweaks = tweaks)
    }

    override suspend fun setMaterialSymbolsDefault(on: Boolean) {
        appearanceState.value = appearanceState.value.copy(materialSymbolsDefault = on)
    }

    override suspend fun setUnknownAppIconFallback(fallback: UnknownAppIconFallback) {
        appearanceState.value = appearanceState.value.copy(unknownAppIconFallback = fallback)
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
