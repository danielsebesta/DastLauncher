package dev.sebesta.dastlauncher.core.datastore.internal

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.sebesta.dastlauncher.core.datastore.SettingsDefaultsReset
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Settings rule 41 via [InstallResetRegistry]: empties the section-4 DataStores and puts the install-ID settings
 * copy back so the next process start does not treat a defaults reset as a lost settings file (rule 67).
 */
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
        /**
         * DataStore names that hold settings section 4 values, plus the custom-font directory the appearance
         * settings own. Favourites, renames, hidden apps, icon choices, widgets and usage live elsewhere and
         * must not appear here.
         */
        val SECTION_4_STORE_NAMES: Set<String> = setOf(
            SETTINGS_STORE,
            "search_settings",
            "web_engine",
            "glance_preferences",
            "fonts",
        )
    }
}
