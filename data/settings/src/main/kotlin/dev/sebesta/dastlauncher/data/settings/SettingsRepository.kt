package dev.sebesta.dastlauncher.data.settings

import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.core.designsystem.theme.FontSize
import dev.sebesta.dastlauncher.core.designsystem.theme.LauncherFont
import dev.sebesta.dastlauncher.core.designsystem.theme.ThemeMode
import dev.sebesta.dastlauncher.core.gestures.GestureAction
import dev.sebesta.dastlauncher.core.gestures.GestureBindings
import dev.sebesta.dastlauncher.core.model.ThumbSide
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

/**
 * Every stored setting (settings spec section 7, customisation spec section 7). Values are read as flows, so a change
 * reaches the screens that show it at once; there is no save step.
 *
 * A stored value that cannot be read, or that names an option this version does not know, falls back to its default
 * and never breaks the others. The theme, icon shape and font choices themselves are kept by `:core:datastore`.
 *
 * Thirteen writers by design (the usage-order pair is one method since #153, gesture bindings since the unification):
 * splitting this interface is tracked follow-up, not done by suppression alone.
 */
@Suppress("TooManyFunctions")
interface SettingsRepository {
    val appearance: Flow<AppearanceSettings>

    val home: Flow<HomeSettings>

    /** The seven gesture bindings (gestures spec section 2.6); defaults until each is changed. */
    val gestures: Flow<GestureBindings>

    /**
     * The scheduled notification summary (parity N5): off with the default times until the user turns it on. A
     * stored value that cannot be read falls back to its default without touching the other.
     */
    val summarySchedule: Flow<SummarySchedule> get() = flowOf(SummarySchedule())

    suspend fun setTheme(theme: ThemeMode)

    /**
     * Writes a whole [AppearanceSettings] at once, for a ready-made theme (parity C13). It is the same fields the
     * single writers cover, in one call so a preset cannot half-apply.
     *
     * One exception: a null [AppearanceSettings.customFont] preserves the picked font instead of removing it.
     * Every [ThemePreset] carries no custom font, and removing the choice deletes the stored file, so applying a
     * preset must not destroy a font the user picked; the preset's bundled/system family takes effect once the
     * custom font is removed explicitly through [setCustomFont]. A non-null custom font is written (and replaces
     * the previous file) as before. The icon tweaks still apply: they are part of the preset's look and, unlike
     * the font file, resetting them loses nothing that cannot be set again.
     */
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

    /** Stores [schedule] in canonical form; the alarm that fires it follows the stored value, not this call. */
    suspend fun setSummarySchedule(schedule: SummarySchedule) = Unit

    suspend fun setAccent(accent: AccentSource)

    /**
     * The black background switch: while on, the [ThemeMode.PureBlack] theme; while off, a [ThemeMode.PureBlack]
     * theme becomes plain [ThemeMode.Dark] and every other theme is left alone.
     */
    suspend fun setPitchBlack(on: Boolean)

    /**
     * The one wallpaper dim, kept by `:core:datastore` as home's dim. Values outside the range, or off the
     * step, are moved to the nearest allowed one before they are stored.
     */
    suspend fun setWallpaperDim(percent: Int)

    /** The shape every app icon is cut to, kept by `:core:datastore` under its stable key. */
    suspend fun setIconShape(shape: AppIconShape)

    /**
     * The family every screen is drawn in (parity C7): a bundled one, or the platform font. The system choice is
     * kept by `:core:datastore` and the bundled one in this module's store under the backup name.
     */
    suspend fun setFont(font: LauncherFont)

    /**
     * The launcher's own text size (parity C7): a step that multiplies the type scale, kept in this module's store
     * under the backup name. Stores without the row ignore it, like the other optional writers below.
     */
    suspend fun setFontSize(size: FontSize) = Unit

    /**
     * The picked font file's reference (parity C8); null removes the choice and deletes the stored file. The file
     * itself is copied by [CustomFontStore] before this is called; the backup never carries it.
     */
    suspend fun setCustomFont(font: CustomFont?) = Unit

    /** True draws monochrome layers as themed glyphs where an app offers one; false (the default) is colour. */
    suspend fun setThemedIcons(on: Boolean)

    /** Stores how icons are reworked: derived glyphs, contrast and inversion. */
    suspend fun setIconTweaks(tweaks: IconTweaks) = Unit

    /** Whether automatic entries use the bundled Material Symbols defaults after pack lookup. */
    suspend fun setMaterialSymbolsDefault(on: Boolean) = Unit

    /** Monogram or ring for unknown apps when Material Symbols is the global icon source. */
    suspend fun setUnknownAppIconFallback(fallback: UnknownAppIconFallback) = Unit

    suspend fun setThumbSide(side: ThumbSide)

    /** Where the user moved home's clock and favourites, kept by `:core:datastore`; 0 is the default place. */
    suspend fun setHomeBlockOffset(offsetDp: Int) = Unit

    /** Home hides the system status bar; a swipe from the top edge reveals it transiently (parity C10). */
    suspend fun setHideStatusBar(on: Boolean) = Unit

    /** Whether home may rotate with the device or stays portrait (parity T6). */
    suspend fun setHomeRotation(rotation: HomeRotation) = Unit

    /** The Dast Button in home's bottom corner, written whole so its three values never half-apply (L7, X5). */
    suspend fun setDastButton(button: DastButtonSettings) = Unit

    /**
     * Android 15's own "hide private space when locked" (app index spec rule 54), off by default and ignored on
     * Android 16+, where the system's flag wins. A launcher-behaviour boolean only; a backup never carries it.
     * Stores without the row ignore it.
     */
    suspend fun setPrivateSpaceHideWhenLocked(on: Boolean) = Unit

    suspend fun setShowFavouriteLabels(on: Boolean)

    suspend fun setShowRail(on: Boolean)

    suspend fun setTickPerLetter(on: Boolean)

    /**
     * The two usage-based home orderings together: the suggested most-used apps at the end of the favourites block
     * (parity H5) and ordering apps inside each letter by usage instead of alphabetically (parity L6). One write for
     * both, so neither toggle can revert the other.
     */
    suspend fun setUsageBasedHomeOrder(showSuggestions: Boolean, sortWithinSectionByUsage: Boolean)

    /** Stores the whole binding map at once; [dev.sebesta.dastlauncher.core.gestures.GestureBindings.Defaults]
     * resets the section. The lock service is a system switch and is never part of this. */
    suspend fun setGestures(bindings: GestureBindings)
}
