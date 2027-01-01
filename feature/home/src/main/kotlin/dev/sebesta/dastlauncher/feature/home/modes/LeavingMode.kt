package dev.sebesta.dastlauncher.feature.home.modes

import dev.sebesta.dastlauncher.core.model.ActiveMode
import dev.sebesta.dastlauncher.core.model.LauncherMode
import dev.sebesta.dastlauncher.core.model.LauncherModes
import java.time.LocalDateTime
import java.time.temporal.ChronoField

internal fun ActiveMode.isLeftEarlyBy(
    chosenModeId: String?,
    modes: List<LauncherMode>,
    endsAt: Long?,
    now: LocalDateTime,
    doNotDisturbOn: Boolean,
): Boolean {
    val current = mode ?: return false
    if (endsAt == null || current.hidden.isEmpty()) return false
    val next = LauncherModes.active(
        modes = modes,
        manualModeId = chosenModeId,
        day = now.dayOfWeek.value,
        minute = now.get(ChronoField.MINUTE_OF_DAY),
        doNotDisturbOn = doNotDisturbOn,
    )
    return next.mode?.id != current.id
}
