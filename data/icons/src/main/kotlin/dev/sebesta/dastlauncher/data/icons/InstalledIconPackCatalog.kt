package dev.sebesta.dastlauncher.data.icons

import android.graphics.drawable.Drawable
import kotlinx.coroutines.flow.StateFlow

/** The installed packs a settings picker can offer, without exposing the resolver's internal mappings. */
interface InstalledIconPackCatalog {
    val installedIconPacks: StateFlow<List<InstalledIconPackOption>>

    /** Discovers installed packs and reads their mappings for the settings picker. */
    suspend fun refreshCatalog()

    /** Loads one representative mapped icon for the settings preview, or null when the pack has none. */
    suspend fun previewIcon(packageName: String): Drawable?
}

/** Display information for an installed icon pack. */
data class InstalledIconPackOption(
    val packageName: String,
    val label: String,
    val themed: Boolean,
)
