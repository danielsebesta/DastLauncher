package dev.sebesta.dastlauncher.feature.home.modes

import dev.sebesta.dastlauncher.core.model.ActiveMode
import dev.sebesta.dastlauncher.core.model.LauncherMode
import dev.sebesta.dastlauncher.core.model.LauncherModes
import java.time.LocalDateTime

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
        minute = now.hour * MINUTES_PER_HOUR + now.minute,
        doNotDisturbOn = doNotDisturbOn,
    )
    return next.mode?.id != current.id
}

private const val MINUTES_PER_HOUR = 60
