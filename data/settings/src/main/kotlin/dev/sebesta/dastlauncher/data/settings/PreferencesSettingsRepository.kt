package dev.sebesta.dastlauncher.data.settings

import androidx.datastore.core.CorruptionException
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import dev.sebesta.dastlauncher.core.datastore.HomeSettingsStore
import dev.sebesta.dastlauncher.core.datastore.LauncherSettingsStore
import dev.sebesta.dastlauncher.core.datastore.SettingsDataStore
import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.core.designsystem.theme.CustomFontState
import dev.sebesta.dastlauncher.core.designsystem.theme.FontSize
import dev.sebesta.dastlauncher.core.designsystem.theme.LauncherFont
import dev.sebesta.dastlauncher.core.designsystem.theme.LauncherFontState
import dev.sebesta.dastlauncher.core.designsystem.theme.ListDensity
import dev.sebesta.dastlauncher.core.designsystem.theme.ThemeMode
import dev.sebesta.dastlauncher.core.gestures.ConfigurableGesture
import dev.sebesta.dastlauncher.core.gestures.GestureAction
import dev.sebesta.dastlauncher.core.gestures.GestureBindings
import dev.sebesta.dastlauncher.core.model.RailLook
import dev.sebesta.dastlauncher.core.model.ThumbSide
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

@Suppress("TooManyFunctions")
@Singleton
internal class PreferencesSettingsRepository @Inject constructor(
    @SettingsDataStore private val dataStore: DataStore<Preferences>,
    private val launcherSettings: LauncherSettingsStore,
    private val homeSettings: HomeSettingsStore,
    private val customFonts: CustomFontStore,
) : SettingsRepository {
    private val values: Flow<Preferences> = dataStore.data.catch { cause ->
        if (cause is IOException || cause is CorruptionException) emit(emptyPreferences()) else throw cause
    }

    private val launcherAppearance: Flow<AppearanceSettings> = combine(
        launcherSettings.themeMode,
        launcherSettings.pitchBlack,
        launcherSettings.iconShape,
        launcherSettings.originalIcons,
    ) { theme, pitchBlack, iconShapeKey, originalIcons ->
        AppearanceSettings(
            theme = theme,
            pitchBlack = pitchBlack,
            iconShape = AppIconShape.fromKey(iconShapeKey),
            originalIcons = originalIcons,
        )
    }

    private val launcherFont: Flow<LauncherFont> =
        combine(values, launcherSettings.useSystemFont) { preferences, system ->
            preferences.launcherFont(systemFont = system)
        }

    override val appearance: Flow<AppearanceSettings> = combine(
        values,
        launcherAppearance,
        launcherFont,
        homeSettings.settings,
    ) { preferences, launcher, font, stored ->
        launcher.copy(
            font = font,
            homeDimPercent = stored.homeDimPercent,
            iconTweaks = preferences.iconTweaks(),
            fontSize = preferences[StoredKeys.FontSize].toFontSize(),
            listDensity = ListDensity.fromKey(preferences[StoredKeys.ListDensity]),
        ).withImportedFont(
            preferences.customFont()?.takeIf { reference -> customFonts.file(reference) != null },
            active = preferences[StoredKeys.CustomFontInactive] != true,
        )
    }.onEach { appearance ->
        CustomFontState.file = appearance.customFont?.let(customFonts::file)
        LauncherFontState.font = appearance.font
    }

    private val blockOffset: Flow<Int> = launcherSettings.homeBlockOffsetDp.catch { cause ->
        if (cause !is IOException && cause !is CorruptionException) throw cause
        emit(LauncherSettingsStore.DEFAULT_HOME_BLOCK_OFFSET_DP)
    }

    override val home: Flow<HomeSettings> =
        combine(values, blockOffset, homeSettings.settings) { preferences, offsetDp, stored ->
            HomeSettings(
                thumbSide = preferences[StoredKeys.ThumbSide].toThumbSide(),
                showFavouriteLabels = preferences[StoredKeys.ShowLabels] ?: true,
                showRail = preferences[StoredKeys.ShowRail] ?: true,
                railLook = preferences.railLook(),
                showRailLettersOnHome = stored.showAlphabetOnHome,
                tickPerLetter = preferences[StoredKeys.TickPerLetter] ?: true,
                showSuggestions = preferences[StoredKeys.ShowSuggestions] ?: true,
                sortWithinSectionByUsage = preferences[StoredKeys.SortWithinSectionByUsage] ?: false,
                blockOffsetDp = offsetDp,
                hideStatusBar = preferences[StoredKeys.HideStatusBar] ?: false,
                rotation = preferences[StoredKeys.HomeRotation].toHomeRotation(),
                dastButton = preferences.dastButton(),
                privateSpaceHideWhenLocked = preferences[StoredKeys.PrivateSpaceHideWhenLocked] ?: false,
            )
        }

    override val summarySchedule: Flow<SummarySchedule> = values.map { preferences ->
        SummarySchedule.fromStored(
            enabled = preferences[StoredKeys.NotificationSummaryEnabled],
            times = preferences[StoredKeys.NotificationSummaryTimes]?.split(','),
        ).copy(collectQuiet = preferences[StoredKeys.CollectQuietNotifications] ?: false)
    }

    override suspend fun setSummarySchedule(schedule: SummarySchedule) {
        val canonical = schedule.normalized()
        dataStore.edit { preferences ->
            preferences[StoredKeys.NotificationSummaryEnabled] = canonical.enabled
            preferences[StoredKeys.CollectQuietNotifications] = canonical.collectQuiet
            preferences[StoredKeys.NotificationSummaryTimes] = canonical.times.joinToString(",") { it.format() }
        }
    }

    override val gestures: Flow<GestureBindings> = values.map { preferences ->
        val defaults = GestureBindings.Defaults
        GestureBindings(
            swipeUp = preferences[StoredKeys.GestureSwipeUp].toBoundGesture(defaults.swipeUp),
            swipeDown = preferences[StoredKeys.GestureSwipeDown].toBoundGesture(defaults.swipeDown),
            doubleTap = preferences[StoredKeys.GestureDoubleTap].toBoundGesture(defaults.doubleTap),
            longPress = preferences[StoredKeys.GestureLongPress].toBoundGesture(defaults.longPress),
            rowSwipeTowardThumb =
            preferences[StoredKeys.GestureRowSwipeTowardThumb].toBoundGesture(defaults.rowSwipeTowardThumb),
            rowSwipeTowardOther =
            preferences[StoredKeys.GestureRowSwipeTowardOther].toBoundGesture(defaults.rowSwipeTowardOther),
            homeWhileHome = preferences[StoredKeys.GestureHomeWhileHome].toBoundGesture(defaults.homeWhileHome),
        )
    }

    override suspend fun setTheme(theme: ThemeMode) {
        launcherSettings.setThemeMode(theme)
    }

    override suspend fun setPitchBlack(on: Boolean) {
        launcherSettings.setPitchBlack(on)
    }

    override suspend fun setWallpaperDim(percent: Int) {
        homeSettings.setHomeDimPercent(percent.toDimPercent())
    }

    override suspend fun setIconShape(shape: AppIconShape) {
        launcherSettings.setIconShape(shape.key)
    }

    override suspend fun setFont(font: LauncherFont) {
        launcherSettings.setUseSystemFont(font == LauncherFont.System)
        dataStore.edit { it[StoredKeys.FontFamily] = font.key }
    }

    override suspend fun setListDensity(density: ListDensity) {
        dataStore.edit { it[StoredKeys.ListDensity] = density.key }
    }

    override suspend fun setFontSize(size: FontSize) {
        dataStore.edit { it[StoredKeys.FontSize] = size.key }
    }

    override suspend fun setCustomFont(font: CustomFont?) {
        if (font != null && !font.fileName.isStoredCustomFontFileName()) return
        val previous = values.first().customFont()
        dataStore.edit { preferences ->
            preferences.remove(StoredKeys.CustomFontInactive)
            if (font == null) {
                preferences.remove(StoredKeys.CustomFontFile)
                preferences.remove(StoredKeys.CustomFontName)
            } else {
                preferences[StoredKeys.CustomFontFile] = font.fileName
                font.displayName?.takeIf { it.isNotBlank() }?.let {
                    preferences[StoredKeys.CustomFontName] = it
                } ?: preferences.remove(StoredKeys.CustomFontName)
            }
        }
        if (previous != null && previous.fileName != font?.fileName) {
            customFonts.delete(previous)
        }
    }

    override suspend fun setCustomFontActive(active: Boolean) {
        dataStore.edit { preferences ->
            if (active) {
                preferences.remove(StoredKeys.CustomFontInactive)
            } else {
                preferences[StoredKeys.CustomFontInactive] = true
            }
        }
    }

    override suspend fun setIconTweaks(tweaks: IconTweaks) {
        dataStore.edit {
            it[StoredKeys.IconContrast] = tweaks.contrastPercent.coerceIn(0, IconTweaks.MAX_CONTRAST_PERCENT)
            it[StoredKeys.IconInvert] = tweaks.invert
        }
    }

    override suspend fun setOriginalIcons(on: Boolean) = launcherSettings.setOriginalIcons(on)

    override suspend fun setHomeBlockOffset(offsetDp: Int) {
        launcherSettings.setHomeBlockOffsetDp(offsetDp)
    }

    override suspend fun setHideStatusBar(on: Boolean) {
        dataStore.edit { it[StoredKeys.HideStatusBar] = on }
    }

    override suspend fun setHomeRotation(rotation: HomeRotation) {
        dataStore.edit { it[StoredKeys.HomeRotation] = rotation.toStoredValue() }
    }

    override suspend fun setDastButton(button: DastButtonSettings) {
        dataStore.edit { preferences ->
            preferences[StoredKeys.DastButtonEnabled] = button.enabled
            preferences[StoredKeys.DastButtonTap] = DastButtonActionCodec.encode(button.tap)
            preferences[StoredKeys.DastButtonSwipeUp] = DastButtonActionCodec.encode(button.swipeUp)
            preferences[StoredKeys.DastButtonUseLogo] = button.useLogo
        }
    }

    override suspend fun setPrivateSpaceHideWhenLocked(on: Boolean) {
        dataStore.edit { it[StoredKeys.PrivateSpaceHideWhenLocked] = on }
    }

    override suspend fun setThumbSide(side: ThumbSide) {
        dataStore.edit { preferences ->
            if (preferences[StoredKeys.ThumbSide].toThumbSide() != side) preferences.swapRowSwipes()
            preferences[StoredKeys.ThumbSide] = side.name.lowercase()
        }
    }

    override suspend fun setShowFavouriteLabels(on: Boolean) {
        dataStore.edit { it[StoredKeys.ShowLabels] = on }
    }

    override suspend fun setShowRail(on: Boolean) {
        dataStore.edit { it[StoredKeys.ShowRail] = on }
    }

    override suspend fun setRailLook(look: RailLook) {
        dataStore.edit { it.setRailLook(look) }
    }

    override suspend fun setShowRailLettersOnHome(on: Boolean) = homeSettings.setShowAlphabetOnHome(on)

    override suspend fun setTickPerLetter(on: Boolean) {
        dataStore.edit { it[StoredKeys.TickPerLetter] = on }
    }

    override suspend fun setUsageBasedHomeOrder(showSuggestions: Boolean, sortWithinSectionByUsage: Boolean) {
        dataStore.edit {
            it[StoredKeys.ShowSuggestions] = showSuggestions
            it[StoredKeys.SortWithinSectionByUsage] = sortWithinSectionByUsage
        }
    }

    override suspend fun setShowSuggestions(on: Boolean) {
        dataStore.edit { it[StoredKeys.ShowSuggestions] = on }
    }

    override suspend fun setSortWithinSectionByUsage(on: Boolean) {
        dataStore.edit { it[StoredKeys.SortWithinSectionByUsage] = on }
    }

    override suspend fun setGesture(gesture: ConfigurableGesture, action: GestureAction) {
        dataStore.edit { it[gesture.storedKey()] = action.toStoredValue() }
    }

    override suspend fun setGestures(bindings: GestureBindings) {
        dataStore.edit { preferences ->
            ConfigurableGesture.entries.forEach { gesture ->
                preferences[gesture.storedKey()] = bindings[gesture].toStoredValue()
            }
        }
    }
}

internal fun Preferences.dastButton(): DastButtonSettings {
    val defaults = DastButtonSettings()
    val legacyTap = if (this[StoredKeys.LegacyCornerActionEnabled] == true) {
        DastButtonAction.QuickActions
    } else {
        legacyActionButtonAction(this[StoredKeys.LegacyActionButtonTap]) ?: defaults.tap
    }
    val legacySwipe = legacyActionButtonAction(this[StoredKeys.LegacyActionButtonSwipeUp]) ?: defaults.swipeUp
    val tap = DastButtonActionCodec.decode(this[StoredKeys.DastButtonTap], legacyTap)
    return DastButtonSettings(
        enabled = this[StoredKeys.DastButtonEnabled] ?: defaults.enabled,
        tap = if (tap == DastButtonAction.Nothing) defaults.tap else tap,
        swipeUp = DastButtonActionCodec.decode(this[StoredKeys.DastButtonSwipeUp], legacySwipe),
        useLogo = this[StoredKeys.DastButtonUseLogo] ?: defaults.useLogo,
    )
}

private fun MutablePreferences.swapRowSwipes() {
    val toward = this[StoredKeys.GestureRowSwipeTowardThumb]
    val other = this[StoredKeys.GestureRowSwipeTowardOther]
    putOrRemove(StoredKeys.GestureRowSwipeTowardThumb, other)
    putOrRemove(StoredKeys.GestureRowSwipeTowardOther, toward)
}

private fun MutablePreferences.putOrRemove(key: Preferences.Key<String>, value: String?) {
    if (value == null) remove(key) else this[key] = value
}

private fun ConfigurableGesture.storedKey(): Preferences.Key<String> = when (this) {
    ConfigurableGesture.SwipeUp -> StoredKeys.GestureSwipeUp
    ConfigurableGesture.SwipeDown -> StoredKeys.GestureSwipeDown
    ConfigurableGesture.DoubleTap -> StoredKeys.GestureDoubleTap
    ConfigurableGesture.LongPress -> StoredKeys.GestureLongPress
    ConfigurableGesture.RowSwipeTowardThumb -> StoredKeys.GestureRowSwipeTowardThumb
    ConfigurableGesture.RowSwipeTowardOther -> StoredKeys.GestureRowSwipeTowardOther
    ConfigurableGesture.HomeWhileHome -> StoredKeys.GestureHomeWhileHome
}
