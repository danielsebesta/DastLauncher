package dev.sebesta.dastlauncher.core.glance

import java.time.Instant

/** Next alarm the caller already loaded. No permission is required to have read it. */
data class NextAlarm(
    val triggerAt: Instant,
)
