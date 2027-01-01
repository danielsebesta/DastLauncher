package dev.sebesta.dastlauncher.feature.settings.fakes

import android.graphics.drawable.Drawable
import dev.sebesta.dastlauncher.data.icons.InstalledIconPackCatalog
import dev.sebesta.dastlauncher.data.icons.InstalledIconPackOption
import kotlinx.coroutines.flow.MutableStateFlow

internal class FakeIconPackCatalog(private val installed: List<String> = emptyList()) : InstalledIconPackCatalog {
    override val installedIconPacks = MutableStateFlow<List<InstalledIconPackOption>>(emptyList())

    override suspend fun refreshCatalog() {
        installedIconPacks.value = installed.map { InstalledIconPackOption(it, label = it, themed = false) }
    }

    override suspend fun previewIcon(packageName: String): Drawable? = null
}
