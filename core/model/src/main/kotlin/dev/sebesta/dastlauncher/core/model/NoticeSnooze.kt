package dev.sebesta.dastlauncher.core.model

import java.time.Duration
import java.time.LocalTime
import java.time.ZonedDateTime

enum class NoticeSnooze {
    QuarterHour,
    Hour,
    Evening,
    ;

    fun delay(now: ZonedDateTime): Duration = when (this) {
        QuarterHour -> Duration.ofMinutes(QUARTER_HOUR_MINUTES)

        Hour -> Duration.ofHours(1)

        Evening -> {
            val today = now.with(evening)
            Duration.between(now, if (today.isAfter(now)) today else today.plusDays(1))
        }
    }

    companion object {
        private const val QUARTER_HOUR_MINUTES = 15L
        val evening: LocalTime = LocalTime.of(18, 0)
    }
}
