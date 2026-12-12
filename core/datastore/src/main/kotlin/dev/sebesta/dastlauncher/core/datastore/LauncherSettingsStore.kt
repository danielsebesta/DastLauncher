package dev.sebesta.dastlauncher.core.datastore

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
}
