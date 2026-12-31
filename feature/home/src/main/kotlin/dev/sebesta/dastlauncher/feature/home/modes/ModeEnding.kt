package dev.sebesta.dastlauncher.feature.home.modes

import dev.sebesta.dastlauncher.core.model.ActiveMode
import dev.sebesta.dastlauncher.core.model.LauncherMode
import dev.sebesta.dastlauncher.core.model.ModeActivation
import dev.sebesta.dastlauncher.core.model.minutesUntilScheduleLeaves
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.temporal.ChronoUnit

internal fun ActiveMode.endsAt(
    modes: List<LauncherMode>,
    now: LocalDateTime,
    timerEndsAt: Long?,
    zone: ZoneId = ZoneId.systemDefault(),
): Long? = when (activation) {
    ModeActivation.Manual -> timerEndsAt

    ModeActivation.Schedule ->
        mode
            ?.let { modes.minutesUntilScheduleLeaves(it.id, now.dayOfWeek.value, now.minuteOfDay) }
            ?.let { now.truncatedTo(ChronoUnit.MINUTES).plusMinutes(it.toLong()).firstMomentIn(zone) }

    ModeActivation.Nfc, ModeActivation.DoNotDisturb, ModeActivation.None -> null
}

private val LocalDateTime.minuteOfDay: Int
    get() = hour * MINUTES_PER_HOUR + minute

private fun LocalDateTime.firstMomentIn(zone: ZoneId): Long {
    val skipped = zone.rules.getTransition(this)?.takeIf { it.isGap }
    return (skipped?.instant ?: atZone(zone).toInstant()).toEpochMilli()
}

private const val MINUTES_PER_HOUR = 60
