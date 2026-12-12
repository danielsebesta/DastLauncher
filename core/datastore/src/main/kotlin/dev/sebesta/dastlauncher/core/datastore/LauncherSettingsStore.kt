package dev.sebesta.dastlauncher.core.datastore

import dev.sebesta.dastlauncher.core.designsystem.theme.ThemeMode
import kotlinx.coroutines.flow.Flow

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
}
