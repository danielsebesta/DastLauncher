package dev.sebesta.dastlauncher.feature.settings.fakes

import android.graphics.drawable.Drawable
import dev.sebesta.dastlauncher.data.icons.InstalledIconPackOption
import dev.sebesta.dastlauncher.feature.settings.GlobalIconPackSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

internal class FakeGlobalIconPackSettings : GlobalIconPackSettings {
    private val selected = MutableStateFlow(emptyList<String>())
    private val installed = MutableStateFlow(
        listOf(
            InstalledIconPackOption("org.example.basic", "Basic icons", themed = false),
            InstalledIconPackOption("org.example.themed", "Themed icons", themed = true),
        ),
    )

    override val selectedPackages = selected.asStateFlow()
    override val installedPacks = installed.asStateFlow()
    val selectedValue: List<String> get() = selected.value

    override suspend fun refreshCatalog() = Unit

    override suspend fun previewIcon(packageName: String): Drawable? = null

    override suspend fun select(packageName: String?) {
        selected.value = packageName?.let(::listOf).orEmpty()
    }
}
