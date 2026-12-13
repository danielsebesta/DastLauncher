package dev.sebesta.dastlauncher.data.icons.choice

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
internal interface IconChoicesModule {
    @Binds
    fun repository(repository: DataStorePerAppIconChoiceRepository): PerAppIconChoiceRepository

    @Binds
    fun choiceSource(repository: DataStorePerAppIconChoiceRepository): PerAppIconChoiceSource

    companion object {
        @Provides
        @Singleton
        @IconChoiceDataStore
        fun iconChoiceStore(@ApplicationContext context: Context): DataStore<Preferences> =
            context.perAppIconChoiceStore

        @Provides
        @IntoSet
        fun iconChoiceResettableStore(@ApplicationContext context: Context): ResettableStore =
            ResettableStores.dataStore(PER_APP_ICON_CHOICE_STORE, context.perAppIconChoiceStore)
    }
}
