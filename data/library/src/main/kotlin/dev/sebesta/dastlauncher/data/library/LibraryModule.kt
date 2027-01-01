package dev.sebesta.dastlauncher.data.library

import android.content.Context
import androidx.room3.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import dev.sebesta.dastlauncher.core.datastore.RecreateOnCorruptionDriver
import dev.sebesta.dastlauncher.core.datastore.ResettableStore
import dev.sebesta.dastlauncher.core.datastore.ResettableStores
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object LibraryModule {
    @Provides
    @Singleton
    fun libraryDatabase(@ApplicationContext context: Context): LibraryDatabase =
        Room.databaseBuilder<LibraryDatabase>(context, DATABASE_NAME)
            .addMigrations(
                LibraryDatabase.MIGRATION_1_2,
                LibraryDatabase.MIGRATION_2_3,
                LibraryDatabase.MIGRATION_3_4,
                LibraryDatabase.MIGRATION_4_5,
                LibraryDatabase.MIGRATION_5_6,
                LibraryDatabase.MIGRATION_6_7,
                LibraryDatabase.MIGRATION_7_8,
            )
            .fallbackToDestructiveMigrationOnDowngrade()
            .setDriver(RecreateOnCorruptionDriver())
            .build()

    @Provides
    @IntoSet
    fun libraryResettableStore(@ApplicationContext context: Context): ResettableStore =
        ResettableStores.database(DATABASE_NAME, context)

    @Provides
    @Singleton
    fun libraryStore(
        database: LibraryDatabase,
        @ApplicationContext context: Context,
    ): LibraryStore = RoomLibraryStore(database, context.packageName)

    @Provides
    @Singleton
    fun modesStore(database: LibraryDatabase): ModesStore = RoomModesStore(database)

    @Provides
    @Singleton
    fun launchHistoryDatabase(@ApplicationContext context: Context): LaunchHistoryDatabase =
        Room.databaseBuilder<LaunchHistoryDatabase>(context, LAUNCH_HISTORY_DATABASE_NAME)
            .fallbackToDestructiveMigrationOnDowngrade()
            .setDriver(RecreateOnCorruptionDriver())
            .build()

    @Provides
    @IntoSet
    fun launchHistoryResettableStore(@ApplicationContext context: Context): ResettableStore =
        ResettableStores.database(LAUNCH_HISTORY_DATABASE_NAME, context)

    @Provides
    @Singleton
    fun launchHistory(
        database: LaunchHistoryDatabase,
        @ApplicationContext context: Context,
    ): LaunchHistory = RoomLaunchHistory(database, context.packageName)

    private const val DATABASE_NAME = "library.db"
    private const val LAUNCH_HISTORY_DATABASE_NAME = "launch-history.db"
}
