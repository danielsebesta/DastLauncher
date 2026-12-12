package dev.sebesta.dastlauncher.feature.glance

import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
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
    fun preferences(preferences: DefaultGlancePreferences): GlancePreferences

    @Binds
    fun nextAlarm(source: PlatformNextAlarmSource): NextAlarmSource

    @Binds
    fun battery(source: PlatformBatterySource): BatterySource

    companion object {
        /** The slot's priority order (glance spec 2.3). Calendar events rank first; their rule joins this list. */
        @Provides
        fun slotRules(alarm: NextAlarmSlotRule, battery: BatterySlotRule): List<GlanceSlotRule> =
            listOf(alarm, battery)
    }
}
