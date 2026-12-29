package dev.sebesta.dastlauncher.feature.settings

import android.graphics.drawable.Drawable
import dev.sebesta.dastlauncher.core.datastore.LauncherSettingsStore
import dev.sebesta.dastlauncher.data.icons.InstalledIconPackCatalog
import dev.sebesta.dastlauncher.data.icons.InstalledIconPackOption
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

internal interface GlobalIconPackSettings {
    val selectedPackages: Flow<List<String>>
    val installedPacks: Flow<List<InstalledIconPackOption>>
    suspend fun refreshCatalog()
    suspend fun select(packageName: String?) = selectAll(listOfNotNull(packageName))
    suspend fun selectAll(packages: List<String>)
    suspend fun previewIcon(packageName: String): Drawable?
}

@Singleton
internal class DataGlobalIconPackSettings @Inject constructor(
    private val store: LauncherSettingsStore,
    private val catalog: InstalledIconPackCatalog,
) : GlobalIconPackSettings {
    override val selectedPackages: Flow<List<String>> = store.iconPacks
    override val installedPacks: Flow<List<InstalledIconPackOption>> = catalog.installedIconPacks

    override suspend fun refreshCatalog() = catalog.refreshCatalog()

    override suspend fun selectAll(packages: List<String>) {
        store.setIconPacks(packages)
    }

    override suspend fun previewIcon(packageName: String): Drawable? = catalog.previewIcon(packageName)
}
