package dev.sebesta.dastlauncher.feature.glance

import android.app.AlarmManager
import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

/** Reads the system's next alarm clock, which needs no permission. */
internal class PlatformNextAlarmSource @Inject constructor(
    @ApplicationContext context: Context,
) : NextAlarmSource {
    private val alarmManager = context.getSystemService(AlarmManager::class.java)

    override fun triggerMillis(): Long? = alarmManager.nextAlarmClock?.triggerTime
}
