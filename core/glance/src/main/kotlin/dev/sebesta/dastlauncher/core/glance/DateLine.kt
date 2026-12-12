package dev.sebesta.dastlauncher.core.glance

import java.time.Instant

/** What replaces the date line. The clock itself is not decided here. */
sealed interface DateLine {
    data object Date : DateLine

    data class Timer(
        val ringing: Boolean,
        val endsAt: Instant,
    ) : DateLine
}
