package dev.sebesta.dastlauncher.feature.glance.domain

internal data class CalendarFacts(
    val permissionGranted: Boolean = false,
    val events: List<CalendarOccurrence> = emptyList(),
)
