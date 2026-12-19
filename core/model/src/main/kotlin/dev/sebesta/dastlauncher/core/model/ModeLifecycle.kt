package dev.sebesta.dastlauncher.core.model

/*
 * Lifecycle state machine for mode triggers: the pure decision layer between
 * Android events (home resumed/paused, a tag discovered, the boundary alarm,
 * modes or the manual pin changing in settings, the clock changing, the
 * process restarting) and Android effects (start/stop the NFC reader,
 * reschedule the one inexact alarm, apply/restore the wallpaper, announce,
 * commit the undo slot). Android code only executes effects; every rule
 * below is unit-tested without a device.
 *
 * Rules (D8/D10/D12/D13 from the modes wiring spec):
 * - NFC is foreground-only. The reader runs only between Foregrounded and
 *   Backgrounded, and a tag reported while backgrounded is ignored even if
 *   a stale reader callback delivers it.
 * - A held tag is not a second tap. Reader-mode presence checking already
 *   suppresses repeats while a tag stays against the phone; this machine
 *   adds a monotonic-time guard so a repeat discovery of the same tag
 *   inside [ModeLifecycle.HELD_TAG_WINDOW_MS] of the accepted tap changes
 *   nothing and announces nothing. A deliberate second tap after the
 *   window returns to automatic (D8).
 * - A manual pin beats NFC and schedule (D10). Pinning clears any NFC
 *   activation, so unpinning later returns to schedule/automatic and never
 *   resurrects a stale NFC activation.
 * - NFC activation is memory-only. A fresh state (process restart, reboot)
 *   has no NFC mode; only the persisted manual pin and the schedule can be
 *   active. Nothing here is ever written to storage.
 * - NFC activation lasts until the next schedule boundary, a manual change
 *   or a second tap. The boundary alarm and a clock change both end it and
 *   re-evaluate from the clock, so a missed or late inexact alarm can only
 *   delay a switch, never pick a wrong mode.
 * - Wallpaper: entering a mode with a wallpaper captures the pre-mode
 *   wallpaper once (best effort, reported back by the Android layer);
 *   moving mode-to-mode keeps that original capture; leaving to no mode or
 *   a wallpaper-less mode restores it only when a capture actually exists.
 *   A lost capture (reboot, OEM refusal) leaves the wallpaper alone rather
 *   than guessing.
 * - Announcements are tokens, not text. A change while home is in the
 *   background is held and announced once on return; the first evaluation
 *   after process start announces nothing.
 * - Undo commits on mode-id change only (D7), never on an activation-reason
 *   change for the same mode.
 *
 * Privacy: tag ids appear only in the incoming event and in the held-tag
 * guard fields of the state; they are never logged, stored or put in an
 * effect or announcement. [ModeLifecycleState.toString] is redacted.
 */

/** What the Android layer must do after a transition, in order. */
sealed interface ModeLifecycleEffect {
    /** Enable NFC reader mode on the foreground activity. */
    data object StartReader : ModeLifecycleEffect

    /** Disable NFC reader mode; no tag may be read while backgrounded. */
    data object StopReader : ModeLifecycleEffect

    /** Recompute the single inexact boundary alarm (arm or cancel). */
    data object RescheduleBoundaryAlarm : ModeLifecycleEffect

    /**
     * Apply [wallpaperRef] for [modeId]. [captureFirst] is true only when
     * no mode wallpaper is currently applied, so the capture is the user's
     * own pre-mode wallpaper, never another mode's.
     */
    data class ApplyWallpaper(
        val modeId: String,
        val wallpaperRef: String,
        val captureFirst: Boolean,
    ) : ModeLifecycleEffect

    /** Restore the captured pre-mode wallpaper; emitted only when one exists. */
    data object RestoreWallpaper : ModeLifecycleEffect

    /** Say this once through the home live region. */
    data class Announce(val announcement: ModeAnnouncement) : ModeLifecycleEffect

    /** Commit the one undo slot because the active mode id changed (D7). */
    data class CommitUndo(val previousModeId: String?, val newModeId: String?) : ModeLifecycleEffect
}

/** TalkBack announcement tokens; the UI maps them to localised strings. */
sealed interface ModeAnnouncement {
    data class ModeOn(val modeName: String, val activation: ModeActivation) : ModeAnnouncement
    data object Automatic : ModeAnnouncement
    data class KeptManualPin(val modeName: String) : ModeAnnouncement
    data object UnknownTag : ModeAnnouncement
}

/** Events the Android layer feeds the machine. */
sealed interface ModeLifecycleEvent {
    /** Home resumed (onResume): reader on, re-evaluate, reschedule, flush announcements. */
    data object Foregrounded : ModeLifecycleEvent

    /** Home paused (onPause): reader off. Nothing else changes. */
    data object Backgrounded : ModeLifecycleEvent

    /**
     * A tag was discovered by the foreground reader. [atMs] is a monotonic
     * clock (elapsed realtime), used only for the held-tag guard.
     */
    data class TagDiscovered(val tagId: String, val atMs: Long) : ModeLifecycleEvent

    /** The inexact boundary alarm fired; re-evaluate from the clock. */
    data object BoundaryFired : ModeLifecycleEvent

    /** Modes or the manual pin changed (settings edit, backup import, pin/unpin). */
    data object ModesOrPinChanged : ModeLifecycleEvent

    /** Wall clock or timezone changed while home was foreground. */
    data object ClockChanged : ModeLifecycleEvent

    /**
     * The process (re)started. NFC activation and any wallpaper capture are
     * gone; the next evaluation derives the active mode from pin + schedule.
     */
    data object ProcessRestarted : ModeLifecycleEvent

    /** Android feedback: wallpaper applied; [captureHeld] = a pre-mode capture exists. */
    data class WallpaperApplied(val modeId: String, val captureHeld: Boolean) : ModeLifecycleEvent

    /** Android feedback: apply failed (unreadable reference, OEM refusal). */
    data class WallpaperApplyFailed(val modeId: String, val captureHeld: Boolean) : ModeLifecycleEvent
}

/** Machine state. Memory-only by construction; never persisted. */
data class ModeLifecycleState(
    val foreground: Boolean = false,
    val evaluated: Boolean = false,
    val nfcActiveModeId: String? = null,
    val activeModeId: String? = null,
    val activeActivation: ModeActivation = ModeActivation.None,
    val appliedWallpaperModeId: String? = null,
    val appliedWallpaperRef: String? = null,
    val wallpaperCaptureHeld: Boolean = false,
    val pendingAnnouncement: ModeAnnouncement? = null,
    val lastTagId: String? = null,
    val lastTagAtMs: Long = Long.MIN_VALUE,
) {
    // Redacted: lastTagId must never reach a log line through this state.
    override fun toString(): String =
        "ModeLifecycleState(foreground=$foreground, evaluated=$evaluated, " +
            "nfcActive=${nfcActiveModeId != null}, activeModeId=$activeModeId, " +
            "activation=$activeActivation, wallpaperApplied=${appliedWallpaperModeId != null}, " +
            "captureHeld=$wallpaperCaptureHeld, pending=${pendingAnnouncement != null})"
}

data class ModeLifecycleTransition(
    val state: ModeLifecycleState,
    val effects: List<ModeLifecycleEffect>,
    val active: ActiveMode,
)

object ModeLifecycle {
    /**
     * Same-tag rediscovery inside this window after an accepted tap is a
     * held tag, not a second tap. Reader presence-check delay is 1 s; a
     * deliberate remove-and-retap inside 1.5 s is treated as held, which
     * only delays the toggle to the next tap.
     */
    const val HELD_TAG_WINDOW_MS: Long = 1_500L

    /**
     * One transition. [modes] and [manualModeId] are the caller's current
     * snapshot; [day]/[minute] are the caller's local clock (ISO day).
     */
    @Suppress("LongMethod")
    fun transition(
        state: ModeLifecycleState,
        event: ModeLifecycleEvent,
        modes: List<LauncherMode>,
        manualModeId: String?,
        day: Int,
        minute: Int,
    ): ModeLifecycleTransition {
        val usable = modes.take(LauncherMode.MAX_MODES)
        return when (event) {
            is ModeLifecycleEvent.WallpaperApplied -> feedback(state, usable, manualModeId, day, minute) {
                if (it.appliedWallpaperModeId == event.modeId) {
                    it.copy(wallpaperCaptureHeld = event.captureHeld)
                } else {
                    it
                }
            }

            is ModeLifecycleEvent.WallpaperApplyFailed -> feedback(state, usable, manualModeId, day, minute) {
                if (it.appliedWallpaperModeId == event.modeId) {
                    // Forget the apply so a later evaluation retries; keep
                    // capture knowledge so the retry does not recapture a
                    // mode wallpaper as if it were the user's own.
                    it.copy(
                        appliedWallpaperModeId = null,
                        appliedWallpaperRef = null,
                        wallpaperCaptureHeld = event.captureHeld,
                    )
                } else {
                    it
                }
            }

            ModeLifecycleEvent.Backgrounded -> {
                val next = state.copy(foreground = false)
                ModeLifecycleTransition(
                    state = next,
                    effects = if (state.foreground) listOf(ModeLifecycleEffect.StopReader) else emptyList(),
                    active = activeOf(next, usable, manualModeId, day, minute),
                )
            }

            is ModeLifecycleEvent.TagDiscovered -> onTag(state, event, usable, manualModeId, day, minute)

            ModeLifecycleEvent.Foregrounded -> evaluate(
                state = validated(state.copy(foreground = true), usable),
                modes = usable,
                manualModeId = manualModeId,
                day = day,
                minute = minute,
                leadingEffects = listOf(
                    ModeLifecycleEffect.StartReader,
                    ModeLifecycleEffect.RescheduleBoundaryAlarm,
                ),
                announceChange = state.evaluated,
                flushPending = true,
            )

            ModeLifecycleEvent.BoundaryFired, ModeLifecycleEvent.ClockChanged -> evaluate(
                // NFC lasts until the next boundary; a clock jump may have
                // crossed it, so both end the NFC activation and re-derive.
                state = validated(state.copy(nfcActiveModeId = null), usable),
                modes = usable,
                manualModeId = manualModeId,
                day = day,
                minute = minute,
                leadingEffects = listOf(ModeLifecycleEffect.RescheduleBoundaryAlarm),
                announceChange = state.evaluated,
                flushPending = false,
            )

            ModeLifecycleEvent.ModesOrPinChanged -> evaluate(
                state = validated(
                    // Pinning beats NFC now and later: clear the NFC
                    // activation so unpinning cannot resurrect it.
                    if (manualModeId != null) state.copy(nfcActiveModeId = null) else state,
                    usable,
                ),
                modes = usable,
                manualModeId = manualModeId,
                day = day,
                minute = minute,
                leadingEffects = listOf(ModeLifecycleEffect.RescheduleBoundaryAlarm),
                announceChange = state.evaluated,
                flushPending = false,
            )

            ModeLifecycleEvent.ProcessRestarted -> evaluate(
                // Fresh memory: no NFC pin resurrects, no capture survives.
                // Foreground is preserved because the caller restarts the
                // machine and then immediately foregrounds it; the reader
                // is (re)started by that Foregrounded event, not here.
                state = ModeLifecycleState(foreground = state.foreground),
                modes = usable,
                manualModeId = manualModeId,
                day = day,
                minute = minute,
                leadingEffects = listOf(ModeLifecycleEffect.RescheduleBoundaryAlarm),
                announceChange = false,
                flushPending = false,
            )
        }
    }

    private fun onTag(
        state: ModeLifecycleState,
        event: ModeLifecycleEvent.TagDiscovered,
        modes: List<LauncherMode>,
        manualModeId: String?,
        day: Int,
        minute: Int,
    ): ModeLifecycleTransition {
        val active = activeOf(state, modes, manualModeId, day, minute)
        // Foreground-only (D8): a stale callback after onPause does nothing.
        if (!state.foreground) return ModeLifecycleTransition(state, emptyList(), active)
        // Held tag: same tag rediscovered inside the guard window.
        val sinceLast = event.atMs - state.lastTagAtMs
        if (event.tagId == state.lastTagId && sinceLast in 0 until HELD_TAG_WINDOW_MS) {
            return ModeLifecycleTransition(state, emptyList(), active)
        }
        val recorded = state.copy(lastTagId = event.tagId, lastTagAtMs = event.atMs)
        return when (val result = ModeTriggers.onNfcTap(modes, manualModeId, state.nfcActiveModeId, event.tagId)) {
            is NfcTapResult.Activate -> evaluate(
                state = recorded.copy(nfcActiveModeId = result.modeId),
                modes = modes,
                manualModeId = manualModeId,
                day = day,
                minute = minute,
                leadingEffects = emptyList(),
                announceChange = true,
                flushPending = false,
                tapFeedback = true,
            )

            NfcTapResult.ReturnToAutomatic -> evaluate(
                state = recorded.copy(nfcActiveModeId = null),
                modes = modes,
                manualModeId = manualModeId,
                day = day,
                minute = minute,
                leadingEffects = emptyList(),
                announceChange = true,
                flushPending = false,
                tapFeedback = true,
            )

            is NfcTapResult.KeptManualPin -> {
                val name = modes.firstOrNull { it.id == result.modeId }?.name.orEmpty()
                ModeLifecycleTransition(
                    state = recorded,
                    effects = listOf(
                        ModeLifecycleEffect.Announce(ModeAnnouncement.KeptManualPin(name)),
                    ),
                    active = active,
                )
            }

            NfcTapResult.UnknownTag -> ModeLifecycleTransition(
                state = recorded,
                effects = listOf(ModeLifecycleEffect.Announce(ModeAnnouncement.UnknownTag)),
                active = active,
            )
        }
    }

    /** Drops an NFC activation whose mode was deleted or unbound. */
    private fun validated(state: ModeLifecycleState, modes: List<LauncherMode>): ModeLifecycleState {
        val nfcId = state.nfcActiveModeId ?: return state
        val stillBound = modes.any { it.id == nfcId && it.nfcTagId != null }
        return if (stillBound) state else state.copy(nfcActiveModeId = null)
    }

    private fun activeOf(
        state: ModeLifecycleState,
        modes: List<LauncherMode>,
        manualModeId: String?,
        day: Int,
        minute: Int,
    ): ActiveMode {
        val nfcTagId = state.nfcActiveModeId
            ?.let { id -> modes.firstOrNull { it.id == id }?.nfcTagId }
        return LauncherModes.active(
            modes = modes,
            manualModeId = manualModeId,
            tappedNfcTagId = nfcTagId,
            day = day,
            minute = minute,
        )
    }

    private fun feedback(
        state: ModeLifecycleState,
        modes: List<LauncherMode>,
        manualModeId: String?,
        day: Int,
        minute: Int,
        update: (ModeLifecycleState) -> ModeLifecycleState,
    ): ModeLifecycleTransition {
        val next = update(state)
        return ModeLifecycleTransition(next, emptyList(), activeOf(next, modes, manualModeId, day, minute))
    }

    @Suppress("CyclomaticComplexMethod")
    private fun evaluate(
        state: ModeLifecycleState,
        modes: List<LauncherMode>,
        manualModeId: String?,
        day: Int,
        minute: Int,
        leadingEffects: List<ModeLifecycleEffect>,
        announceChange: Boolean,
        flushPending: Boolean,
        tapFeedback: Boolean = false,
    ): ModeLifecycleTransition {
        val active = activeOf(state, modes, manualModeId, day, minute)
        val effects = leadingEffects.toMutableList()
        var next = state.copy(
            evaluated = true,
            activeModeId = active.mode?.id,
            activeActivation = active.activation,
        )

        // Wallpaper follows the active mode (D12).
        val desired = active.mode?.takeIf { it.wallpaperRef != null }
        if (desired?.id != state.appliedWallpaperModeId || desired?.wallpaperRef != state.appliedWallpaperRef) {
            if (desired != null) {
                effects += ModeLifecycleEffect.ApplyWallpaper(
                    modeId = desired.id,
                    wallpaperRef = desired.wallpaperRef.orEmpty(),
                    captureFirst = state.appliedWallpaperModeId == null && !state.wallpaperCaptureHeld,
                )
                next = next.copy(
                    appliedWallpaperModeId = desired.id,
                    appliedWallpaperRef = desired.wallpaperRef,
                )
            } else if (state.appliedWallpaperModeId != null) {
                if (state.wallpaperCaptureHeld) effects += ModeLifecycleEffect.RestoreWallpaper
                next = next.copy(
                    appliedWallpaperModeId = null,
                    appliedWallpaperRef = null,
                    wallpaperCaptureHeld = false,
                )
            }
        }

        // Undo commits on mode-id change only (D7), never on first evaluation.
        if (state.evaluated && state.activeModeId != active.mode?.id) {
            effects += ModeLifecycleEffect.CommitUndo(state.activeModeId, active.mode?.id)
        }

        val changed = state.activeModeId != active.mode?.id ||
            state.activeActivation != active.activation
        val announcement = when {
            announceChange && (changed || tapFeedback) -> announcementFor(active)
            flushPending -> state.pendingAnnouncement
            else -> null
        }
        if (announcement != null) {
            if (next.foreground) {
                effects += ModeLifecycleEffect.Announce(announcement)
                next = next.copy(pendingAnnouncement = null)
            } else {
                // Held for the next Foregrounded; a newer change replaces it.
                next = next.copy(pendingAnnouncement = announcement)
            }
        } else if (flushPending) {
            next = next.copy(pendingAnnouncement = null)
        }

        return ModeLifecycleTransition(next, effects, active)
    }

    private fun announcementFor(active: ActiveMode): ModeAnnouncement =
        active.mode?.let { ModeAnnouncement.ModeOn(it.name, active.activation) }
            ?: ModeAnnouncement.Automatic
}
