package dev.sebesta.dastlauncher.feature.home.modes

import android.content.Context
import android.os.SystemClock
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.sebesta.dastlauncher.core.model.ActiveMode
import dev.sebesta.dastlauncher.core.model.LauncherMode
import dev.sebesta.dastlauncher.core.model.ModeActivation
import dev.sebesta.dastlauncher.core.model.ModeAnnouncement
import dev.sebesta.dastlauncher.core.model.ModeLifecycle
import dev.sebesta.dastlauncher.core.model.ModeLifecycleEffect
import dev.sebesta.dastlauncher.core.model.ModeLifecycleEvent
import dev.sebesta.dastlauncher.core.model.ModeLifecycleState
import dev.sebesta.dastlauncher.data.library.ModesStore
import dev.sebesta.dastlauncher.data.settings.ModesOverrideStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.time.LocalDateTime
import javax.inject.Inject
import javax.inject.Singleton

/*
 * Executes the pure ModeLifecycle state machine against Android: owns the
 * machine state, the latest modes/pin snapshot, the boundary alarm and the
 * wallpaper applier, and publishes the active mode for the home overlay.
 *
 * One singleton for the process, started lazily by whichever comes first:
 * home foregrounding or the boundary receiver waking a dead process. All
 * transitions run on the main dispatcher under one lock, so a tag callback,
 * an alarm and a settings change can never interleave; wallpaper IO is
 * serialised separately and reports back as a machine event.
 *
 * Nothing here persists trigger state: the NFC activation and the wallpaper
 * capture live in memory only, so a reboot returns to pin + schedule and
 * never resurrects an NFC pin. No polling, no foreground service, no
 * network, no location.
 */
@Singleton
class ModeLifecycleController @Inject constructor(
    @ApplicationContext private val context: Context,
    private val modesStore: ModesStore,
    private val overrideStore: ModesOverrideStore,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val lock = Mutex()
    private val wallpaperLock = Mutex()
    private val wallpaperApplier = ModeWallpaperApplier(context)

    private var started = false
    private var snapshotLoaded = false
    private val pendingEvents = mutableListOf<ModeLifecycleEvent>()
    private var state = ModeLifecycleState()
    private var modes: List<LauncherMode> = emptyList()
    private var manualModeId: String? = null

    private val _activeMode = MutableStateFlow(ActiveMode(null, ModeActivation.None))

    /** The active mode and why, for the home overlay and the switcher row. */
    val activeMode: StateFlow<ActiveMode> = _activeMode.asStateFlow()

    private val _announcements = MutableSharedFlow<ModeAnnouncement>(extraBufferCapacity = 4)

    /** One-shot TalkBack announcements; home renders them in a polite live region. */
    val announcements: SharedFlow<ModeAnnouncement> = _announcements.asSharedFlow()

    private val _modeIdChanges = MutableSharedFlow<Pair<String?, String?>>(extraBufferCapacity = 4)

    /**
     * Active mode-id changes (previous to new), for the one-slot undo
     * coordinator to commit on (D7). Activation-reason changes for the same
     * mode are not emitted.
     */
    val modeIdChanges: SharedFlow<Pair<String?, String?>> = _modeIdChanges.asSharedFlow()

    private val _boundaryFired = MutableSharedFlow<Unit>(extraBufferCapacity = 1)

    /**
     * A boundary alarm has been evaluated (and the next one armed). For a composed home to re-resolve
     * its own snapshot at once; deliberately separate from [modeIdChanges], which also fires for pin
     * and NFC changes the host already sees and must not mistake for a boundary. No replay: a home that
     * was not composed re-evaluates on its next start, from the clock, so nothing is lost.
     */
    val boundaryFired: SharedFlow<Unit> = _boundaryFired.asSharedFlow()

    /**
     * Starts collecting modes + pin. Idempotent; the first snapshot is
     * evaluated without an announcement, later ones are settings changes.
     * The boundary alarm is (re)armed from that first snapshot, which is
     * also how a reboot is healed: alarms do not survive it, but the first
     * home start or boundary wake re-derives everything from the clock, so
     * no BOOT_COMPLETED receiver or permission is needed.
     */
    fun start() {
        if (started) return
        started = true
        scope.launch {
            modesStore.modes.combine(overrideStore.manualModeId) { modes, manual -> modes to manual }
                .collect { (nextModes, nextManual) ->
                    dispatch(ModeLifecycleEvent.ModesOrPinChanged, nextModes, nextManual)
                }
        }
    }

    /** Home onResume. The reader itself is activity-bound; see ModeLifecycleEffect. */
    fun onForegrounded() {
        start()
        scope.launch { dispatch(ModeLifecycleEvent.Foregrounded) }
    }

    /** Home onPause. */
    fun onBackgrounded() {
        scope.launch { dispatch(ModeLifecycleEvent.Backgrounded) }
    }

    /** A tag from the foreground reader; safe to call from the binder thread. */
    fun onTagDiscovered(tagId: String) {
        val atMs = SystemClock.elapsedRealtime()
        scope.launch { dispatch(ModeLifecycleEvent.TagDiscovered(tagId, atMs)) }
    }

    /**
     * The boundary alarm fired, possibly in a fresh process. Suspends until
     * the first modes/pin snapshot is loaded and the boundary has been
     * evaluated and the next alarm armed, so the receiver can hold the
     * process with goAsync exactly that long. Wallpaper IO stays async and
     * best-effort: if the process dies first, the next home start applies it.
     */
    suspend fun handleBoundaryFired() {
        start()
        if (!snapshotLoaded) {
            val (firstModes, firstManual) =
                modesStore.modes.combine(overrideStore.manualModeId) { modes, manual -> modes to manual }
                    .first()
            dispatch(ModeLifecycleEvent.ModesOrPinChanged, firstModes, firstManual)
        }
        dispatch(ModeLifecycleEvent.BoundaryFired)
        _boundaryFired.tryEmit(Unit)
    }

    /** Wall clock or timezone changed while home was foreground. */
    fun onClockChanged() {
        scope.launch { dispatch(ModeLifecycleEvent.ClockChanged) }
    }

    private suspend fun dispatch(
        event: ModeLifecycleEvent,
        nextModes: List<LauncherMode>? = null,
        nextManualModeId: String? = null,
        snapshotChanged: Boolean = nextModes != null,
    ) {
        lock.withLock {
            // Events that arrive before the first snapshot (home resumed or
            // the alarm woke a dead process) are queued and replayed in
            // order right after it, never evaluated against empty modes.
            if (!snapshotLoaded && !snapshotChanged) {
                pendingEvents += event
                return
            }
            dispatchLocked(event, nextModes, nextManualModeId, snapshotChanged)
            if (snapshotLoaded && pendingEvents.isNotEmpty()) {
                val replay = pendingEvents.toList()
                pendingEvents.clear()
                replay.forEach { dispatchLocked(it, null, null, snapshotChanged = false) }
            }
        }
    }

    private fun dispatchLocked(
        event: ModeLifecycleEvent,
        nextModes: List<LauncherMode>?,
        nextManualModeId: String?,
        snapshotChanged: Boolean,
    ) {
        if (snapshotChanged) {
            modes = nextModes.orEmpty()
            manualModeId = nextManualModeId
            snapshotLoaded = true
        }
        val now = LocalDateTime.now()
        val transition = ModeLifecycle.transition(
            state = state,
            event = event,
            modes = modes,
            manualModeId = manualModeId,
            day = now.dayOfWeek.value,
            minute = now.hour * MINUTES_PER_HOUR + now.minute,
        )
        state = transition.state
        _activeMode.value = transition.active
        transition.effects.forEach { effect -> execute(effect) }
    }

    private fun execute(effect: ModeLifecycleEffect) {
        when (effect) {
            // Reader start/stop is executed by ModeLifecycleEffect, which
            // owns the activity; the machine still decides when, and the
            // effect order there mirrors onResume/onPause exactly.
            ModeLifecycleEffect.StartReader, ModeLifecycleEffect.StopReader -> Unit

            ModeLifecycleEffect.RescheduleBoundaryAlarm ->
                ModeBoundaryAlarm.reschedule(context, modes)

            is ModeLifecycleEffect.ApplyWallpaper -> scope.launch {
                val result = wallpaperLock.withLock {
                    withContext(Dispatchers.IO) {
                        wallpaperApplier.apply(effect.modeId, effect.wallpaperRef, effect.captureFirst)
                    }
                }
                dispatch(
                    if (result.applied) {
                        ModeLifecycleEvent.WallpaperApplied(effect.modeId, result.captureHeld)
                    } else {
                        ModeLifecycleEvent.WallpaperApplyFailed(effect.modeId, result.captureHeld)
                    },
                )
            }

            ModeLifecycleEffect.RestoreWallpaper -> scope.launch {
                wallpaperLock.withLock {
                    withContext(Dispatchers.IO) { wallpaperApplier.restore() }
                }
            }

            is ModeLifecycleEffect.Announce -> _announcements.tryEmit(effect.announcement)

            is ModeLifecycleEffect.CommitUndo ->
                _modeIdChanges.tryEmit(effect.previousModeId to effect.newModeId)
        }
    }

    private companion object {
        const val MINUTES_PER_HOUR: Int = 60
    }
}
