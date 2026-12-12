package dev.sebesta.dastlauncher.feature.glance.domain

import java.time.Instant

/** Active countdown the caller already noticed. [ringing] stays up until the caller reports it dismissed. */
internal data class RunningTimer(
    val endsAt: Instant,
    val ringing: Boolean,
)
