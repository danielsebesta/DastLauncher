package dev.sebesta.dastlauncher.core.datastore.internal

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.sebesta.dastlauncher.core.datastore.SettingsDefaultsReset
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class RegistrySettingsDefaultsReset @Inject constructor(
    @ApplicationContext private val context: Context,
    private val registry: InstallResetRegistry,
) : SettingsDefaultsReset {
    override suspend fun reset() {
        registry.resetNamed(SECTION_4_STORE_NAMES)
        val referenceId = InstallIdFile(context.noBackupFilesDir).read() ?: return
        DataStoreInstallId(context.settingsStore).writeInstallId(referenceId)
    }

    companion object {
        val SECTION_4_STORE_NAMES: Set<String> = setOf(
            SETTINGS_STORE,
            "search_settings",
            "web_engine",
            "glance_preferences",
            "weather_preferences",
            "fonts",
        )
    }
}
