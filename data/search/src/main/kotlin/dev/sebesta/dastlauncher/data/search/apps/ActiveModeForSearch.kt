package dev.sebesta.dastlauncher.data.search.apps

import dev.sebesta.dastlauncher.core.model.LauncherMode
import dev.sebesta.dastlauncher.core.model.LauncherModes
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.time.LocalDateTime

/**
 * The mode whose hidden apps search must not show, resolved from the stored
 * modes and the manual pin: manual pin first, then the schedule covering
 * now, exactly [LauncherModes.active]'s order (D10).
 *
 * Two honest limits, both because the resolved active mode lives in
 * `:feature:home` (`ModeLifecycleController.activeMode`), which search may
 * not depend on:
 * - An NFC-activated mode is not seen here. Its hidden apps stay findable
 *   in search until the mode is pinned or scheduled. Closing this needs the
 *   controller's flow moved below both features (or bound behind an
 *   interface in a lower module), not a second NFC state here.
 * - The schedule is re-evaluated when the modes, the pin or the app index
 *   change, not at the boundary minute itself: search left open across a
 *   boundary keeps the previous mode until one of those changes. No polling
 *   is added for this; the boundary alarm belongs to home.
 */
fun activeModeForSearch(
    modes: Flow<List<LauncherMode>>,
    manualModeId: Flow<String?>,
    now: () -> LocalDateTime = { LocalDateTime.now() },
): Flow<LauncherMode?> = combine(modes, manualModeId) { stored, manual ->
    val at = now()
    LauncherModes.active(
        modes = stored,
        manualModeId = manual,
        tappedNfcTagId = null,
        day = at.dayOfWeek.value,
        minute = at.hour * MINUTES_PER_HOUR + at.minute,
    ).mode
}

private const val MINUTES_PER_HOUR = 60
