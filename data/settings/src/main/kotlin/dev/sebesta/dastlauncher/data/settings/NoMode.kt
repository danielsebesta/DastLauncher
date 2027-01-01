package dev.sebesta.dastlauncher.data.settings

import dev.sebesta.dastlauncher.core.model.LauncherMode
import dev.sebesta.dastlauncher.core.model.LauncherModes
import dev.sebesta.dastlauncher.core.model.ModeAutomation
import dev.sebesta.dastlauncher.core.model.ModeTriggers
import dev.sebesta.dastlauncher.core.model.automation
import java.time.Duration
import java.time.ZonedDateTime
import java.time.temporal.ChronoUnit

suspend fun ModesOverrideStore.chooseNoMode(modes: List<LauncherMode>, now: ZonedDateTime = ZonedDateTime.now()) {
    val untilNextStart = modes.durationUntilNextStart(now)
    when {
        modes.automation() == ModeAutomation.None -> setManualModeId(null)
        untilNextStart != null -> startTimer(LauncherModes.NO_MODE, untilNextStart)
        else -> setManualModeId(LauncherModes.NO_MODE)
    }
}

internal fun List<LauncherMode>.durationUntilNextStart(now: ZonedDateTime): Duration? {
    val minutes = ModeTriggers.minutesUntilNextStart(
        modes = this,
        day = now.dayOfWeek.value,
        minute = now.hour * MINUTES_PER_HOUR + now.minute,
    ) ?: return null
    val start = now.toLocalDateTime().truncatedTo(ChronoUnit.MINUTES).plusMinutes(minutes.toLong()).atZone(now.zone)
    return Duration.between(now, start)
}

private const val MINUTES_PER_HOUR = 60
