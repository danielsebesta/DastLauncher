package dev.sebesta.dastlauncher.data.settings

import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.core.designsystem.theme.FontSize
import dev.sebesta.dastlauncher.core.designsystem.theme.LauncherFont
import dev.sebesta.dastlauncher.core.designsystem.theme.ThemeMode
import dev.sebesta.dastlauncher.core.gestures.GestureBindings
import dev.sebesta.dastlauncher.core.model.ThumbSide
import kotlinx.coroutines.flow.Flow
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
        setAccent(next.accent)
        setWallpaperDim(next.homeDimPercent)
        setIconShape(next.iconShape)
        setFont(next.font)
        setFontSize(next.fontSize)
        setThemedIcons(next.themedIcons)
        setIconTweaks(next.iconTweaks)
        setMaterialSymbolsDefault(next.materialSymbolsDefault)
        setUnknownAppIconFallback(next.unknownAppIconFallback)
        next.customFont?.let { setCustomFont(it) }
    }

    suspend fun setSummarySchedule(schedule: SummarySchedule) = Unit

    suspend fun setAccent(accent: AccentSource)

    suspend fun setPitchBlack(on: Boolean)

    suspend fun setWallpaperDim(percent: Int)

    suspend fun setIconShape(shape: AppIconShape)

    suspend fun setFont(font: LauncherFont)

    suspend fun setFontSize(size: FontSize) = Unit

    suspend fun setCustomFont(font: CustomFont?) = Unit

    suspend fun setThemedIcons(on: Boolean)

    suspend fun setIconTweaks(tweaks: IconTweaks) = Unit

    suspend fun setMaterialSymbolsDefault(on: Boolean) = Unit

    suspend fun setUnknownAppIconFallback(fallback: UnknownAppIconFallback) = Unit

    suspend fun setThumbSide(side: ThumbSide)

    suspend fun setHomeBlockOffset(offsetDp: Int) = Unit

    suspend fun setHideStatusBar(on: Boolean) = Unit

    suspend fun setHomeRotation(rotation: HomeRotation) = Unit

    suspend fun setDastButton(button: DastButtonSettings) = Unit

    suspend fun setPrivateSpaceHideWhenLocked(on: Boolean) = Unit

    suspend fun setShowFavouriteLabels(on: Boolean)

    suspend fun setShowRail(on: Boolean)

    suspend fun setTickPerLetter(on: Boolean)

    suspend fun setUsageBasedHomeOrder(showSuggestions: Boolean, sortWithinSectionByUsage: Boolean)

    suspend fun setGestures(bindings: GestureBindings)
}
