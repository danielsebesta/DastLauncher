package dev.sebesta.dastlauncher.core.model

import java.time.LocalDateTime
import java.time.temporal.ChronoField

fun ActiveMode.isLeftBy(
    chosenModeId: String?,
    modes: List<LauncherMode>,
    now: LocalDateTime,
    doNotDisturbOn: Boolean,
): Boolean {
    val current = mode ?: return false
    if (current.hidden.isEmpty()) return false
    val next = LauncherModes.active(
        modes = modes,
        manualModeId = chosenModeId,
        day = now.dayOfWeek.value,
        minute = now.get(ChronoField.MINUTE_OF_DAY),
        doNotDisturbOn = doNotDisturbOn,
    )
    return next.mode?.id != current.id
}
