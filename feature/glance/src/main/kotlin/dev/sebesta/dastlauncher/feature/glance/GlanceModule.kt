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
    fun nextAlarm(source: PlatformNextAlarmSource): NextAlarmSource

    @Binds
    fun battery(source: PlatformBatterySource): BatterySource

    @Binds
    fun doNotDisturb(source: PlatformDoNotDisturbSource): DoNotDisturbSource

    @Binds
    @Singleton
    fun calendarAccess(access: AndroidCalendarAccess): CalendarAccess

    @Binds
    fun nextCalendar(source: PlatformNextCalendarSource): NextCalendarSource

    @Binds
    @Singleton
    fun mediaVisibility(visibility: RepositoryGlanceMediaVisibility): GlanceMediaVisibility

    companion object {
        /** The header's settings until the settings screen can change them: the spec defaults. */
        @Provides
        @Singleton
        fun preferences(): GlancePreferences = DefaultGlancePreferences()

        /**
         * The slot's priority order (glance spec 2.3): an imminent calendar event, the alarm, the battery, a later
         * calendar event, and last the prompt that asks for `READ_CALENDAR`.
         */
        @Provides
        fun slotRules(
            source: NextCalendarSource,
            access: CalendarAccess,
            text: CalendarEventText,
            alarm: NextAlarmSlotRule,
            battery: BatterySlotRule,
            prompt: CalendarPromptSlotRule,
        ): List<GlanceSlotRule> = listOf(
            NextCalendarSlotRule(source, access, text, NextCalendarSlotRule.Window.Imminent),
            alarm,
            battery,
            NextCalendarSlotRule(source, access, text, NextCalendarSlotRule.Window.Later),
            prompt,
        )
    }
}
