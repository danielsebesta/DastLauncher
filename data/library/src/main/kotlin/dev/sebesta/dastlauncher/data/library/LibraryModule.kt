package dev.sebesta.dastlauncher.data.library

import android.content.Context
import androidx.room3.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object LibraryModule {
    @Provides
    @Singleton
    fun libraryDatabase(@ApplicationContext context: Context): LibraryDatabase =
        Room.databaseBuilder<LibraryDatabase>(context, DATABASE_NAME).build()

    @Provides
    @Singleton
    fun libraryStore(
        database: LibraryDatabase,
        @ApplicationContext context: Context,
    ): LibraryStore = RoomLibraryStore(database, context.packageName)

    @Provides
    @Singleton
    fun launchHistoryDatabase(@ApplicationContext context: Context): LaunchHistoryDatabase =
        Room.databaseBuilder<LaunchHistoryDatabase>(context, LAUNCH_HISTORY_DATABASE_NAME).build()

    @Provides
    @Singleton
    fun launchHistory(
        database: LaunchHistoryDatabase,
        @ApplicationContext context: Context,
    ): LaunchHistory = RoomLaunchHistory(database, context.packageName)

    private const val DATABASE_NAME = "library.db"
    private const val LAUNCH_HISTORY_DATABASE_NAME = "launch-history.db"
}
