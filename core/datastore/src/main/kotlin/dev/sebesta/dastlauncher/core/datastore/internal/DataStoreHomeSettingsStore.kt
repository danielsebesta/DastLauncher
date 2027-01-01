package dev.sebesta.dastlauncher.core.datastore.internal

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.sebesta.dastlauncher.core.datastore.HomeSettings
import dev.sebesta.dastlauncher.core.datastore.HomeSettingsStore
import dev.sebesta.dastlauncher.core.datastore.readableData
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import javax.inject.Inject

internal class DataStoreHomeSettingsStore(
    private val store: DataStore<Preferences>,
) : HomeSettingsStore {
    @Inject
    constructor(@ApplicationContext context: Context) : this(context.settingsStore)

    private val data = store.readableData()

    override val settings: Flow<HomeSettings> = data.map { preferences ->
        val defaults = HomeSettings()
        HomeSettings(
            showAlphabetOnHome = preferences[SHOW_ALPHABET] ?: defaults.showAlphabetOnHome,
            homeDimPercent = (preferences[DIM_PERCENT] ?: defaults.homeDimPercent).coerceDim(),
        )
    }.distinctUntilChanged()

    override suspend fun setShowAlphabetOnHome(show: Boolean) {
        store.edit { it[SHOW_ALPHABET] = show }
    }

    override suspend fun setHomeDimPercent(percent: Int) {
        store.edit { it[DIM_PERCENT] = percent.coerceDim() }
    }

    private fun Int.coerceDim(): Int = coerceIn(0, HomeSettings.MAX_DIM_PERCENT)

    private companion object {
        val SHOW_ALPHABET = booleanPreferencesKey("home_show_alphabet")
        val DIM_PERCENT = intPreferencesKey("home_dim_percent")
    }
}
