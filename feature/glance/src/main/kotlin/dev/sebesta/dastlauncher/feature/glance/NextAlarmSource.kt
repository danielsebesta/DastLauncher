package dev.sebesta.dastlauncher.feature.glance

internal interface NextAlarmSource {
    fun triggerMillis(): Long?
}
