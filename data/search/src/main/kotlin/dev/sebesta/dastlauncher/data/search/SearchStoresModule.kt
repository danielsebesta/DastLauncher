package dev.sebesta.dastlauncher.data.search

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import dev.sebesta.dastlauncher.core.datastore.ResettableStore
import dev.sebesta.dastlauncher.core.datastore.ResettableStores
import dev.sebesta.dastlauncher.data.search.WebEngineRepository
import dev.sebesta.dastlauncher.data.search.WebPrivacyAcknowledgements
import dev.sebesta.dastlauncher.data.search.preferences.SEARCH_SETTINGS_STORE
import dev.sebesta.dastlauncher.data.search.preferences.SearchPreferencesDataStore
import dev.sebesta.dastlauncher.data.search.preferences.searchSettingsStore
import dev.sebesta.dastlauncher.data.search.web.DataStoreWebEngineRepository
import dev.sebesta.dastlauncher.data.search.web.WEB_ENGINE_STORE
import dev.sebesta.dastlauncher.data.search.web.webEngineStore
import javax.inject.Singleton

/** The persistent stores of search, each registered so a fresh install starts empty. */
@Module
@InstallIn(SingletonComponent::class)
internal object SearchStoresModule {
    @Provides
    @IntoSet
    fun searchSettingsResettableStore(@ApplicationContext context: Context): ResettableStore =
        ResettableStores.dataStore(SEARCH_SETTINGS_STORE, context.searchSettingsStore)

    @Provides
    @Singleton
    @SearchPreferencesDataStore
    fun searchPreferencesStore(@ApplicationContext context: Context): DataStore<Preferences> =
        context.searchSettingsStore

    @Provides
    @Singleton
    fun dataStoreWebEngineRepository(@ApplicationContext context: Context): DataStoreWebEngineRepository =
        DataStoreWebEngineRepository(context.webEngineStore)

    @Provides
    fun webEngineRepository(repository: DataStoreWebEngineRepository): WebEngineRepository = repository

    @Provides
    fun webPrivacyAcknowledgements(repository: DataStoreWebEngineRepository): WebPrivacyAcknowledgements = repository

    @Provides
    @IntoSet
    fun webEngineResettableStore(@ApplicationContext context: Context): ResettableStore =
        ResettableStores.dataStore(WEB_ENGINE_STORE, context.webEngineStore)
}
