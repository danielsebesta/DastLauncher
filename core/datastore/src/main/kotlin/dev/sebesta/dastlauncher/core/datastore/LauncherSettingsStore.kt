package dev.sebesta.dastlauncher.core.datastore

import dev.sebesta.dastlauncher.core.designsystem.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

/**
 * The launcher's settings, for the settings screens and the parts of the app that follow a setting. New values arrive
 * on the flows as they are written; nothing here blocks.
 */
interface LauncherSettingsStore {
    /**
     * The icon packs in use, by package name, the first pack tried first (icon pack spec rule 9). Empty means the
     * platform's own icons: installing a pack never adds it (rule 10).
     */
    val iconPacks: Flow<List<String>>

    /**
     * Sets which icon packs are in use and their order; the first pack is tried first. Repeats are dropped, the order
     * is otherwise kept as given.
     */
    suspend fun setIconPacks(ordered: List<String>)

    /** Whether automatic app icons use the bundled Material Symbols defaults after pack lookup. */
    val materialSymbolsDefault: Flow<Boolean> get() = flowOf(false)

    suspend fun setMaterialSymbolsDefault(enabled: Boolean) = Unit

    /** Storage key for icons of unknown apps when Material Symbols is on (`app_icon`, `monogram` or `ring`). */
    val unknownAppIconFallbackKey: Flow<String> get() = flowOf("app_icon")

    suspend fun setUnknownAppIconFallbackKey(key: String) = Unit

    /**
     * Whether home hides notifications the system suppressed under the current interruption filter
     * (Do Not Disturb and modes). On by default: turning it off shows every badge and preview as before.
     */
    val respectDoNotDisturb: Flow<Boolean>

    /** Sets whether home respects Do Not Disturb; see [respectDoNotDisturb]. */
    suspend fun setRespectDoNotDisturb(respect: Boolean)

    /** The theme the user chose; [ThemeMode.System] until they choose one (design brief, section 11). */
    val themeMode: Flow<ThemeMode>

    suspend fun setThemeMode(mode: ThemeMode)

    /**
     * The stable key of the icon shape the user chose, or null while they have not chosen one, which means the
     * device's own mask. The keys belong to the design system's icon shape; this store only keeps the text.
     */
    val iconShape: Flow<String?>

    /** Remembers the icon shape under its stable [key]. */
    suspend fun setIconShape(key: String)

    /**
     * True when the bundled Allo font is off and the system font is used instead. False (the default) means Allo.
     */
    val useSystemFont: Flow<Boolean>

    /** Sets whether the system font replaces the bundled Allo font. */
    suspend fun setUseSystemFont(value: Boolean)

    /**
     * How far the user moved home's clock and favourites from their default place, in dp: positive is down. Home
     * narrows it further to what the current window can show.
     */
    val homeBlockOffsetDp: Flow<Int> get() = flowOf(0)

    /** Sets [homeBlockOffsetDp], clamped to [HOME_BLOCK_OFFSET_RANGE_DP]; 0 restores the default place. */
    suspend fun setHomeBlockOffsetDp(offsetDp: Int) = Unit

    companion object {
        /** From the header margin under the status bar to more than any window can use. */
        val HOME_BLOCK_OFFSET_RANGE_DP = -32..600
    }
}
