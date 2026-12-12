package dev.sebesta.dastlauncher.feature.glance.domain

import java.time.Instant

/** Next alarm the caller already loaded. No permission is required to have read it. */
internal data class NextAlarm(
    val triggerAt: Instant,
)
