package dev.sebesta.dastlauncher.data.icons

import android.graphics.drawable.Drawable
import kotlinx.coroutines.flow.StateFlow

interface InstalledIconPackCatalog {
    val installedIconPacks: StateFlow<List<InstalledIconPackOption>>

    suspend fun refreshCatalog()

    suspend fun previewIcon(packageName: String): Drawable?

    suspend fun previewDrawableName(packageName: String): String? = null
}

data class InstalledIconPackOption(
    val packageName: String,
    val label: String,
    val themed: Boolean,
)
