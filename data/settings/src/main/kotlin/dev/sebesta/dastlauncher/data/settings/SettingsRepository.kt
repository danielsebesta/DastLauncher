package dev.sebesta.dastlauncher.data.settings

import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.core.designsystem.theme.ThemeMode
import dev.sebesta.dastlauncher.core.model.ThumbSide
import kotlinx.coroutines.flow.Flow

/**
 * Every stored setting (settings spec section 7, customisation spec section 7). Values are read as flows, so a change
 * reaches the screens that show it at once; there is no save step.
 *
 * A stored value that cannot be read, or that names an option this version does not know, falls back to its default
 * and never breaks the others. The theme, icon shape and font choices themselves are kept by `:core:datastore`.
 */
interface SettingsRepository {
    val appearance: Flow<AppearanceSettings>

    val home: Flow<HomeSettings>

    suspend fun setTheme(theme: ThemeMode)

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

    /** True uses the platform font instead of the bundled Allo font, kept by `:core:datastore`. */
    suspend fun setUseSystemFont(on: Boolean)

    suspend fun setThumbSide(side: ThumbSide)

    suspend fun setShowFavouriteLabels(on: Boolean)

    suspend fun setShowRail(on: Boolean)

    suspend fun setTickPerLetter(on: Boolean)

    /**
     * The two usage-based home orderings together: the suggested most-used apps at the end of the favourites block
     * (parity H5) and ordering apps inside each letter by usage instead of alphabetically (parity L6). One write for
     * both, so neither toggle can revert the other.
     */
    suspend fun setUsageBasedHomeOrder(showSuggestions: Boolean, sortWithinSectionByUsage: Boolean)
}
