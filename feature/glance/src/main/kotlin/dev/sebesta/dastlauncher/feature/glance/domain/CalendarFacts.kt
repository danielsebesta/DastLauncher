package dev.sebesta.dastlauncher.feature.glance.domain

/** Calendar permission and the occurrences the caller already loaded for the personal profile. */
internal data class CalendarFacts(
    val permissionGranted: Boolean = false,
    val events: List<CalendarOccurrence> = emptyList(),
)
