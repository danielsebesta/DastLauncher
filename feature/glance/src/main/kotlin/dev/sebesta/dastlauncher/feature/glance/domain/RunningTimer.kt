package dev.sebesta.dastlauncher.feature.glance.domain

import java.time.Instant

internal data class RunningTimer(
    val endsAt: Instant,
    val ringing: Boolean,
)
