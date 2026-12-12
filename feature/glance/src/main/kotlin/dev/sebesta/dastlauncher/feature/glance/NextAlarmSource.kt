package dev.sebesta.dastlauncher.feature.glance

/** The alarm the system will ring next, read without any permission (`AlarmManager.getNextAlarmClock`). */
internal interface NextAlarmSource {
    /** When the next alarm rings, or null when none is set. */
    fun triggerMillis(): Long?
}
