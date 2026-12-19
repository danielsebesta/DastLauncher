package dev.sebesta.dastlauncher.data.icons.picker

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import dev.sebesta.dastlauncher.core.datastore.ResettableStore
import dev.sebesta.dastlauncher.core.datastore.ResettableStores
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject
import javax.inject.Qualifier
import javax.inject.Singleton

internal const val ICON_PICKER_HISTORY_STORE = "icon_picker_history"

internal val Context.iconPickerHistoryStore by preferencesDataStore(
    name = ICON_PICKER_HISTORY_STORE,
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
)

/** The picker recents/favourites store, distinct from the per-app choice store. */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class IconPickerHistoryDataStore

@Singleton
internal class DataStoreIconPickerHistoryRepository @Inject constructor(
    @IconPickerHistoryDataStore private val store: DataStore<Preferences>,
) : IconPickerHistoryRepository {
    override val recents: Flow<List<String>> = keys(RECENTS_KEY)

    override val favourites: Flow<List<String>> = keys(FAVOURITES_KEY)

    override suspend fun recordPick(key: String) {
        store.edit { preferences ->
            preferences[RECENTS_KEY] = IconPickerHistory.encode(
                IconPickerHistory.recordPick(IconPickerHistory.decode(preferences[RECENTS_KEY]), key),
            )
        }
    }

    override suspend fun toggleFavourite(key: String): Boolean {
        var nowFavourite = false
        store.edit { preferences ->
            val next = IconPickerHistory.toggleFavourite(
                IconPickerHistory.decode(preferences[FAVOURITES_KEY]),
                key,
            )
            nowFavourite = key in next
            preferences[FAVOURITES_KEY] = IconPickerHistory.encode(next)
        }
        return nowFavourite
    }

    override suspend fun clearRecents() {
        store.edit { preferences -> preferences.remove(RECENTS_KEY) }
    }

    private fun keys(key: Preferences.Key<String>): Flow<List<String>> = store.data
        .catch { error -> if (error is IOException) emit(emptyPreferences()) else throw error }
        .map { preferences -> IconPickerHistory.decode(preferences[key]) }

    private companion object {
        val RECENTS_KEY = stringPreferencesKey("recents")
        val FAVOURITES_KEY = stringPreferencesKey("favourites")
    }
}

@Module
@InstallIn(SingletonComponent::class)
internal interface IconPickerHistoryModule {
    @Binds
    fun repository(repository: DataStoreIconPickerHistoryRepository): IconPickerHistoryRepository

    companion object {
        @Provides
        @Singleton
        @IconPickerHistoryDataStore
        fun iconPickerHistoryStore(@ApplicationContext context: Context): DataStore<Preferences> =
            context.iconPickerHistoryStore

        @Provides
        @IntoSet
        fun iconPickerHistoryResettableStore(@ApplicationContext context: Context): ResettableStore =
            ResettableStores.dataStore(ICON_PICKER_HISTORY_STORE, context.iconPickerHistoryStore)
    }
}
