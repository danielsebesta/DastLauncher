package dev.sebesta.dastlauncher.core.datastore.internal

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.first

internal class DataStoreInstallId(private val store: DataStore<Preferences>) : SettingsInstallId {
    override suspend fun installId(): String? = store.data.first()[INSTALL_ID]

    override suspend fun writeInstallId(installId: String) {
        store.edit { preferences -> preferences[INSTALL_ID] = installId }
    }

    private companion object {
        val INSTALL_ID = stringPreferencesKey("install_id")
    }
}
