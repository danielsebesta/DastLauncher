package dev.sebesta.dastlauncher.data.search.apps

import dev.sebesta.dastlauncher.core.model.LauncherMode
import dev.sebesta.dastlauncher.core.model.LauncherModes
import dev.sebesta.dastlauncher.data.library.withDoNotDisturb
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.time.LocalDateTime

fun activeModeForSearch(
    modes: Flow<List<LauncherMode>>,
    manualModeId: Flow<String?>,
    doNotDisturbOn: Flow<Boolean>,
    now: () -> LocalDateTime = { LocalDateTime.now() },
): Flow<LauncherMode?> = combine(modes.withDoNotDisturb(doNotDisturbOn), manualModeId) { under, manual ->
    val at = now()
    LauncherModes.active(
        modes = under.modes,
        manualModeId = manual,
        tappedNfcTagId = null,
        day = at.dayOfWeek.value,
        minute = at.hour * MINUTES_PER_HOUR + at.minute,
        doNotDisturbOn = under.doNotDisturbOn,
    ).mode
}

private const val MINUTES_PER_HOUR = 60
