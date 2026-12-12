package dev.sebesta.dastlauncher.core.glance

/** Calendar permission and the occurrences the caller already loaded for the personal profile. */
data class CalendarFacts(
    val permissionGranted: Boolean = false,
    val events: List<CalendarOccurrence> = emptyList(),
)
