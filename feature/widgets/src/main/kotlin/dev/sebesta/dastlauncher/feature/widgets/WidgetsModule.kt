package dev.sebesta.dastlauncher.feature.widgets

import android.content.Context
import androidx.room3.Room
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import dev.sebesta.dastlauncher.core.datastore.RecreateOnCorruptionDriver
import dev.sebesta.dastlauncher.core.datastore.ResettableStore
import dev.sebesta.dastlauncher.core.datastore.ResettableStores
import dev.sebesta.dastlauncher.feature.widgets.bind.AndroidWidgetManagerGateway
import dev.sebesta.dastlauncher.feature.widgets.bind.AndroidWidgetProfiles
import dev.sebesta.dastlauncher.feature.widgets.bind.WidgetManagerGateway
import dev.sebesta.dastlauncher.feature.widgets.bind.WidgetProfiles
import dev.sebesta.dastlauncher.feature.widgets.data.RoomWidgetPlacementStore
import dev.sebesta.dastlauncher.feature.widgets.data.WidgetDatabase
import dev.sebesta.dastlauncher.feature.widgets.data.WidgetPlacementStore
import dev.sebesta.dastlauncher.feature.widgets.host.AndroidWidgetHostGateway
import dev.sebesta.dastlauncher.feature.widgets.host.WidgetHostGateway
import dev.sebesta.dastlauncher.feature.widgets.picker.AndroidWidgetCatalog
import dev.sebesta.dastlauncher.feature.widgets.picker.WidgetCatalog
import dev.sebesta.dastlauncher.feature.widgets.pin.AndroidWidgetPinRequests
import dev.sebesta.dastlauncher.feature.widgets.pin.WidgetPinRequests
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal interface WidgetsModule {
    @Binds
    fun hostGateway(impl: AndroidWidgetHostGateway): WidgetHostGateway

    @Binds
    fun managerGateway(impl: AndroidWidgetManagerGateway): WidgetManagerGateway

    @Binds
    fun profiles(impl: AndroidWidgetProfiles): WidgetProfiles

    @Binds
    fun catalog(impl: AndroidWidgetCatalog): WidgetCatalog

    @Binds
    fun pinRequests(impl: AndroidWidgetPinRequests): WidgetPinRequests

    companion object {
        private const val DATABASE_NAME = "widgets.db"

        @Provides
        @Singleton
        fun widgetDatabase(@ApplicationContext context: Context): WidgetDatabase =
            Room.databaseBuilder<WidgetDatabase>(context, DATABASE_NAME)
                .addMigrations(
                    WidgetDatabase.MIGRATION_1_2,
                    WidgetDatabase.MIGRATION_2_3,
                    WidgetDatabase.MIGRATION_3_4,
                    WidgetDatabase.MIGRATION_4_5,
                    WidgetDatabase.MIGRATION_5_6,
                )
                // A downgrade or an unreadable file recreates the placements rather than crashing the home
                // screen; every ordinary upgrade still runs the explicit migrations above.
                .fallbackToDestructiveMigrationOnDowngrade()
                .setDriver(RecreateOnCorruptionDriver())
                .build()

        @Provides
        @IntoSet
        fun widgetResettableStore(@ApplicationContext context: Context): ResettableStore =
            ResettableStores.database(DATABASE_NAME, context)

        @Provides
        @Singleton
        fun placementStore(database: WidgetDatabase): WidgetPlacementStore = RoomWidgetPlacementStore(database)
    }
}
