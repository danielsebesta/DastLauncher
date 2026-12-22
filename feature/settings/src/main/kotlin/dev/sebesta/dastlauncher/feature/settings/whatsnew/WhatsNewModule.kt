package dev.sebesta.dastlauncher.feature.settings.whatsnew

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import dev.sebesta.dastlauncher.core.datastore.ResettableStore
import dev.sebesta.dastlauncher.core.datastore.ResettableStores
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal interface WhatsNewModule {
    @Binds
    fun changelogSource(source: AssetChangelogSource): ChangelogSource

    @Binds
    fun seenChangelog(seen: DataStoreSeenChangelog): SeenChangelog

    companion object {
        @Provides
        @Singleton
        @WhatsNewDataStore
        fun whatsNewStore(@ApplicationContext context: Context): DataStore<Preferences> = context.whatsNewStore

        @Provides
        @IntoSet
        fun whatsNewResettableStore(@ApplicationContext context: Context): ResettableStore =
            ResettableStores.dataStore(WHATS_NEW_STORE, context.whatsNewStore)
    }
}
