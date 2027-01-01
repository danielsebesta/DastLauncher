package dev.sebesta.dastlauncher.core.model

import java.time.LocalDateTime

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
        minute = now.hour * MINUTES_PER_HOUR + now.minute,
        doNotDisturbOn = doNotDisturbOn,
    )
    return next.mode?.id != current.id
}

private const val MINUTES_PER_HOUR = 60
