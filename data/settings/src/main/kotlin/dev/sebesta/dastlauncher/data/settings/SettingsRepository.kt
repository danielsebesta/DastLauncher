package dev.sebesta.dastlauncher.data.settings

import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.core.designsystem.theme.FontSize
import dev.sebesta.dastlauncher.core.designsystem.theme.LauncherFont
import dev.sebesta.dastlauncher.core.designsystem.theme.ListDensity
import dev.sebesta.dastlauncher.core.designsystem.theme.ThemeMode
import dev.sebesta.dastlauncher.core.gestures.ConfigurableGesture
import dev.sebesta.dastlauncher.core.gestures.GestureAction
import dev.sebesta.dastlauncher.core.gestures.GestureBindings
import dev.sebesta.dastlauncher.core.model.RailLook
import dev.sebesta.dastlauncher.core.model.ThumbSide
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf

@Suppress("TooManyFunctions")
interface SettingsRepository {
    val appearance: Flow<AppearanceSettings>

    val home: Flow<HomeSettings>

    val gestures: Flow<GestureBindings>

    val summarySchedule: Flow<SummarySchedule> get() = flowOf(SummarySchedule())

    suspend fun setTheme(theme: ThemeMode)

    suspend fun setAppearance(next: AppearanceSettings) {
        setTheme(next.theme)
        setWallpaperDim(next.homeDimPercent)
        setIconShape(next.iconShape)
        setFont(next.font)
        setFontSize(next.fontSize)
        setListDensity(next.listDensity)
        setIconTweaks(next.iconTweaks)
        setOriginalIcons(next.originalIcons)
        next.customFont?.let { setCustomFont(it) }
    }

    suspend fun setSummarySchedule(schedule: SummarySchedule) = Unit

    suspend fun setPitchBlack(on: Boolean)

    suspend fun setWallpaperDim(percent: Int)

    suspend fun setIconShape(shape: AppIconShape)

    suspend fun setFont(font: LauncherFont)

    suspend fun setFontSize(size: FontSize) = Unit

    suspend fun setListDensity(density: ListDensity) = Unit

    suspend fun setCustomFont(font: CustomFont?) = Unit

    suspend fun setCustomFontActive(active: Boolean) = Unit

    suspend fun setIconTweaks(tweaks: IconTweaks) = Unit

    suspend fun setOriginalIcons(on: Boolean) = Unit

    suspend fun setThumbSide(side: ThumbSide)

    suspend fun setHomeBlockOffset(offsetDp: Int) = Unit

    suspend fun setHideStatusBar(on: Boolean) = Unit

    suspend fun setHomeRotation(rotation: HomeRotation) = Unit

    suspend fun setDastButton(button: DastButtonSettings) = Unit

    suspend fun setPrivateSpaceHideWhenLocked(on: Boolean) = Unit

    suspend fun setShowFavouriteLabels(on: Boolean)

    suspend fun setShowRail(on: Boolean)

    suspend fun setRailLook(look: RailLook) = Unit

    suspend fun setShowRailLettersOnHome(on: Boolean) = Unit

    suspend fun setTickPerLetter(on: Boolean)

    suspend fun setUsageBasedHomeOrder(showSuggestions: Boolean, sortWithinSectionByUsage: Boolean)

    suspend fun setShowSuggestions(on: Boolean) {
        setUsageBasedHomeOrder(showSuggestions = on, sortWithinSectionByUsage = home.first().sortWithinSectionByUsage)
    }

    suspend fun setSortWithinSectionByUsage(on: Boolean) {
        setUsageBasedHomeOrder(showSuggestions = home.first().showSuggestions, sortWithinSectionByUsage = on)
    }

    suspend fun setGestures(bindings: GestureBindings)

    suspend fun setGesture(gesture: ConfigurableGesture, action: GestureAction) {
        setGestures(gestures.first().with(gesture, action))
    }
}
