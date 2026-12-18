package dev.sebesta.dastlauncher.data.settings

import androidx.datastore.core.CorruptionException
import androidx.datastore.core.DataStore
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
import dev.sebesta.dastlauncher.core.designsystem.theme.ThemeMode
import dev.sebesta.dastlauncher.core.gestures.ConfigurableGesture
import dev.sebesta.dastlauncher.core.gestures.GestureBindings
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

/**
 * The settings in one Preferences DataStore file. The theme, icon shape and font choices are delegated to
 * [LauncherSettingsStore], which keeps them in the same file, and the wallpaper dim to [HomeSettingsStore], which has
 * kept that one value for home since before the slider existed; the values here are stored under stable names that
 * survive storage changes, so an export can carry them (settings spec rule 50); the names are the ones of the backup
 * format.
 *
 * A damaged file is treated as empty, which leaves every value at its default (settings spec section 3).
 */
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
        launcherSettings.iconShape,
        launcherSettings.materialSymbolsDefault,
        launcherSettings.unknownAppIconFallbackKey,
    ) { theme, iconShapeKey, symbolsDefault, unknownFallbackKey ->
        AppearanceSettings(
            theme = theme,
            iconShape = AppIconShape.fromKey(iconShapeKey),
            materialSymbolsDefault = symbolsDefault,
            unknownAppIconFallback = UnknownAppIconFallback.fromStorageKey(unknownFallbackKey),
        )
    }

    /** The font the two stores hold together: the platform choice, or the bundled family this module stores. */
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
            accent = preferences.accent(),
            homeDimPercent = stored.homeDimPercent,
            themedIcons = preferences[StoredKeys.ThemedIcons] ?: false,
            iconTweaks = preferences.iconTweaks(),
            fontSize = preferences[StoredKeys.FontSize].toFontSize(),
            customFont = preferences.customFont()
                ?.takeIf { reference -> customFonts.file(reference) != null },
        )
    }.onEach { appearance ->
        // The theme cannot take AppearanceSettings (the app module wires it), so the resolved file is
        // published for the design system to pick up; a missing file publishes null and the default returns.
        CustomFontState.file = appearance.customFont?.let(customFonts::file)
        // The glance clock's heavy face is read outside the type scale, so the family is published too.
        LauncherFontState.font = appearance.font
    }

    private val blockOffset: Flow<Int> = launcherSettings.homeBlockOffsetDp.catch { cause ->
        if (cause is IOException || cause is CorruptionException) emit(0) else throw cause
    }

    override val home: Flow<HomeSettings> = combine(values, blockOffset) { preferences, offsetDp ->
        HomeSettings(
            thumbSide = preferences[StoredKeys.ThumbSide].toThumbSide(),
            showFavouriteLabels = preferences[StoredKeys.ShowLabels] ?: true,
            showRail = preferences[StoredKeys.ShowRail] ?: true,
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
        )
    }

    override suspend fun setSummarySchedule(schedule: SummarySchedule) {
        val canonical = schedule.normalized()
        dataStore.edit { preferences ->
            preferences[StoredKeys.NotificationSummaryEnabled] = canonical.enabled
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

    override suspend fun setAccent(accent: AccentSource) {
        dataStore.edit { preferences ->
            when (accent) {
                AccentSource.Wallpaper -> preferences[StoredKeys.AccentSource] = WALLPAPER

                is AccentSource.Preset -> {
                    preferences[StoredKeys.AccentSource] = PRESET
                    preferences[StoredKeys.PresetAccent] = accent.name
                }

                is AccentSource.Custom -> {
                    preferences[StoredKeys.AccentSource] = CUSTOM
                    preferences[StoredKeys.CustomAccent] = accent.argb
                }
            }
        }
    }

    override suspend fun setPitchBlack(on: Boolean) {
        if (on) {
            launcherSettings.setThemeMode(ThemeMode.PureBlack)
        } else if (launcherSettings.themeMode.first() == ThemeMode.PureBlack) {
            launcherSettings.setThemeMode(ThemeMode.Dark)
        }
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

    override suspend fun setFontSize(size: FontSize) {
        dataStore.edit { it[StoredKeys.FontSize] = size.key }
    }

    override suspend fun setCustomFont(font: CustomFont?) {
        // Fail closed: a reference that is not a plain stored name is never persisted, and the current choice
        // (and its file) is left exactly as it was. Import only ever produces `font-<uuid>` names.
        if (font != null && !font.fileName.isStoredCustomFontFileName()) return
        val previous = values.first().customFont()
        dataStore.edit { preferences ->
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

    override suspend fun setThemedIcons(on: Boolean) {
        dataStore.edit { it[StoredKeys.ThemedIcons] = on }
    }

    override suspend fun setIconTweaks(tweaks: IconTweaks) {
        dataStore.edit {
            it[StoredKeys.IconDeriveGlyph] = tweaks.deriveGlyph
            it[StoredKeys.IconContrast] = tweaks.contrastPercent.coerceIn(0, IconTweaks.MAX_CONTRAST_PERCENT)
            it[StoredKeys.IconInvert] = tweaks.invert
        }
    }

    override suspend fun setMaterialSymbolsDefault(on: Boolean) = launcherSettings.setMaterialSymbolsDefault(on)

    override suspend fun setUnknownAppIconFallback(fallback: UnknownAppIconFallback) {
        launcherSettings.setUnknownAppIconFallbackKey(fallback.storageKey)
    }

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
        dataStore.edit { it[StoredKeys.ThumbSide] = side.name.lowercase() }
    }

    override suspend fun setShowFavouriteLabels(on: Boolean) {
        dataStore.edit { it[StoredKeys.ShowLabels] = on }
    }

    override suspend fun setShowRail(on: Boolean) {
        dataStore.edit { it[StoredKeys.ShowRail] = on }
    }

    override suspend fun setTickPerLetter(on: Boolean) {
        dataStore.edit { it[StoredKeys.TickPerLetter] = on }
    }

    override suspend fun setUsageBasedHomeOrder(showSuggestions: Boolean, sortWithinSectionByUsage: Boolean) {
        dataStore.edit {
            it[StoredKeys.ShowSuggestions] = showSuggestions
            it[StoredKeys.SortWithinSectionByUsage] = sortWithinSectionByUsage
        }
    }

    override suspend fun setGestures(bindings: GestureBindings) {
        dataStore.edit { preferences ->
            ConfigurableGesture.entries.forEach { gesture ->
                preferences[gesture.storedKey()] = bindings[gesture].toStoredValue()
            }
        }
    }
}

/**
 * The Dast Button as stored. Before it was first written, an install that had the corner quick actions (parity X5)
 * on reads Quick actions as its tap, so that button keeps doing what it did; otherwise the search button's own
 * stored actions carry over, and the defaults rule when there are none. The tap never reads as
 * [DastButtonAction.Nothing]: the switch turns the button off instead.
 */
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

private fun ConfigurableGesture.storedKey(): Preferences.Key<String> = when (this) {
    ConfigurableGesture.SwipeUp -> StoredKeys.GestureSwipeUp
    ConfigurableGesture.SwipeDown -> StoredKeys.GestureSwipeDown
    ConfigurableGesture.DoubleTap -> StoredKeys.GestureDoubleTap
    ConfigurableGesture.LongPress -> StoredKeys.GestureLongPress
    ConfigurableGesture.RowSwipeTowardThumb -> StoredKeys.GestureRowSwipeTowardThumb
    ConfigurableGesture.RowSwipeTowardOther -> StoredKeys.GestureRowSwipeTowardOther
    ConfigurableGesture.HomeWhileHome -> StoredKeys.GestureHomeWhileHome
}
