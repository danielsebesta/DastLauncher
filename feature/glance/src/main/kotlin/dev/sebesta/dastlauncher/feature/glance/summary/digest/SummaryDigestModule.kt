package dev.sebesta.dastlauncher.feature.glance.summary.digest

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal interface SummaryDigestModule {
    @Binds
    fun alarms(alarms: AndroidSummaryAlarms): SummaryAlarms

    @Binds
    fun clock(clock: SystemSummaryClock): SummaryClock

    @Binds
    fun notifier(notifier: AndroidSummaryNotifier): SummaryNotifier
}
