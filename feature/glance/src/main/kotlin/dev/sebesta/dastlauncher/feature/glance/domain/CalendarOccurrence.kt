package dev.sebesta.dastlauncher.feature.glance.domain

import java.time.Instant

internal data class CalendarOccurrence(
    val id: String,
    val title: String,
    val start: Instant,
    val endExclusive: Instant,
    val allDay: Boolean,
    val cancelled: Boolean = false,
    val declined: Boolean = false,
)
