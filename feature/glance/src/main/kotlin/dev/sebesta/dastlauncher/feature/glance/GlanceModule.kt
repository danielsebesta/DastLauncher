package dev.sebesta.dastlauncher.feature.glance

import android.content.Context
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import dev.sebesta.dastlauncher.core.common.IoDispatcher
import dev.sebesta.dastlauncher.core.datastore.ResettableStore
import dev.sebesta.dastlauncher.core.datastore.ResettableStores
import dev.sebesta.dastlauncher.feature.glance.bluetooth.BLUETOOTH_GLANCE_STORE
import dev.sebesta.dastlauncher.feature.glance.bluetooth.bluetoothGlanceStore
import dev.sebesta.dastlauncher.feature.glance.weather.WEATHER_STORE
import dev.sebesta.dastlauncher.feature.glance.weather.weatherStore
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal interface GlanceModule {
    @Binds
    @Singleton
    fun clock(clock: SystemGlanceClock): GlanceClock

    @Binds
    fun slots(slots: DeviceGlanceSlots): GlanceSlots

    @Binds
    fun launcher(launcher: AndroidGlanceLauncher): GlanceLauncher

    @Binds
    fun nextAlarm(source: PlatformNextAlarmSource): NextAlarmSource

    @Binds
    fun battery(source: PlatformBatterySource): BatterySource

    @Binds
    @Singleton
    fun calendarAccess(access: AndroidCalendarAccess): CalendarAccess

    @Binds
    fun nextCalendar(source: AsyncNextCalendarSource): NextCalendarSource

    @Binds
    @Singleton
    fun mediaVisibility(visibility: RepositoryGlanceMediaVisibility): GlanceMediaVisibility

    @Binds
    @Singleton
    fun preferences(preferences: DataStoreGlancePreferences): GlancePreferences

    @Binds
    @Singleton
    fun mutablePreferences(preferences: DataStoreGlancePreferences): MutableGlancePreferences

    companion object {
        @Provides
        @Singleton
        @GlanceScope
        fun glanceScope(@IoDispatcher dispatcher: CoroutineDispatcher): CoroutineScope =
            CoroutineScope(SupervisorJob() + dispatcher)

        @Provides
        @IntoSet
        @Singleton
        fun glancePreferencesResettableStore(@ApplicationContext context: Context): ResettableStore =
            ResettableStores.dataStore(GLANCE_PREFERENCES_STORE, context.glancePreferencesStore)

        @Provides
        @IntoSet
        @Singleton
        fun bluetoothGlanceResettableStore(@ApplicationContext context: Context): ResettableStore =
            ResettableStores.dataStore(BLUETOOTH_GLANCE_STORE, context.bluetoothGlanceStore)

        @Provides
        @IntoSet
        @Singleton
        fun weatherResettableStore(@ApplicationContext context: Context): ResettableStore =
            ResettableStores.dataStore(WEATHER_STORE, context.weatherStore)

        @Provides
        fun slotRules(
            source: NextCalendarSource,
            access: CalendarAccess,
            text: CalendarEventText,
            preferences: GlancePreferences,
            alarm: NextAlarmSlotRule,
            battery: BatterySlotRule,
            prompt: CalendarPromptSlotRule,
        ): List<GlanceSlotRule> = listOf(
            NextCalendarSlotRule(source, access, text, NextCalendarSlotRule.Window.Imminent, preferences),
            alarm,
            battery,
            NextCalendarSlotRule(source, access, text, NextCalendarSlotRule.Window.Later, preferences),
            NextCalendarSlotRule(source, access, text, NextCalendarSlotRule.Window.AllDay, preferences),
            prompt,
        )
    }
}
