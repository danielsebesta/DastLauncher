package dev.sebesta.dastlauncher.feature.glance.domain

import java.time.Instant

internal data class NextAlarm(
    val triggerAt: Instant,
)
