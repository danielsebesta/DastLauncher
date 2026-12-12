package dev.sebesta.dastlauncher.feature.glance.domain

import java.time.Instant

/** What replaces the date line. The clock itself is not decided here. */
internal sealed interface DateLine {
    data object Date : DateLine

    data class Timer(
        val ringing: Boolean,
        val endsAt: Instant,
    ) : DateLine
}
