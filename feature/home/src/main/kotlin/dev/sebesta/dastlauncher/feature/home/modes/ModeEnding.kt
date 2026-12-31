package dev.sebesta.dastlauncher.feature.home.modes

import dev.sebesta.dastlauncher.core.model.ActiveMode
import dev.sebesta.dastlauncher.core.model.ModeActivation
import dev.sebesta.dastlauncher.core.model.minutesUntilEnd
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.temporal.ChronoUnit

internal fun ActiveMode.endsAt(
    now: LocalDateTime,
    timerEndsAt: Long?,
    zone: ZoneId = ZoneId.systemDefault(),
): Long? = when (activation) {
    ModeActivation.Manual -> timerEndsAt

    ModeActivation.Schedule ->
        mode?.schedule
            ?.minutesUntilEnd(day = now.dayOfWeek.value, minute = now.hour * MINUTES_PER_HOUR + now.minute)
            ?.let { now.truncatedTo(ChronoUnit.MINUTES).plusMinutes(it.toLong()) }
            ?.atZone(zone)
            ?.toInstant()
            ?.toEpochMilli()

    ModeActivation.Nfc, ModeActivation.DoNotDisturb, ModeActivation.None -> null
}

private const val MINUTES_PER_HOUR = 60
