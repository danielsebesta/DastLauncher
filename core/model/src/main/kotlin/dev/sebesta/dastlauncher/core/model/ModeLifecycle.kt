package dev.sebesta.dastlauncher.core.model

sealed interface ModeLifecycleEffect {
    data object StartReader : ModeLifecycleEffect

    data object StopReader : ModeLifecycleEffect

    data object RescheduleBoundaryAlarm : ModeLifecycleEffect

    data class ApplyWallpaper(
        val modeId: String,
        val wallpaperRef: String,
        val captureFirst: Boolean,
    ) : ModeLifecycleEffect

    data object RestoreWallpaper : ModeLifecycleEffect

    data class Announce(val announcement: ModeAnnouncement) : ModeLifecycleEffect

    data class CommitUndo(val previousModeId: String?, val newModeId: String?) : ModeLifecycleEffect
}

sealed interface ModeAnnouncement {
    data class ModeOn(val modeName: String, val activation: ModeActivation) : ModeAnnouncement
    data object Automatic : ModeAnnouncement
    data class KeptManualPin(val modeName: String) : ModeAnnouncement
    data object UnknownTag : ModeAnnouncement
}

sealed interface ModeLifecycleEvent {
    data object Foregrounded : ModeLifecycleEvent

    data object Backgrounded : ModeLifecycleEvent

    data class TagDiscovered(val tagId: String, val atMs: Long) : ModeLifecycleEvent

    data object BoundaryFired : ModeLifecycleEvent

    data object ModesOrPinChanged : ModeLifecycleEvent

    data object ClockChanged : ModeLifecycleEvent

    data class DoNotDisturbChanged(val on: Boolean) : ModeLifecycleEvent

    data object ProcessRestarted : ModeLifecycleEvent

    data class WallpaperApplied(val modeId: String, val captureHeld: Boolean) : ModeLifecycleEvent

    data class WallpaperApplyFailed(val modeId: String, val captureHeld: Boolean) : ModeLifecycleEvent
}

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
    val doNotDisturbOn: Boolean = false,
) {
    override fun toString(): String =
        "ModeLifecycleState(foreground=$foreground, evaluated=$evaluated, " +
            "nfcActive=${nfcActiveModeId != null}, activeModeId=$activeModeId, " +
            "activation=$activeActivation, wallpaperApplied=${appliedWallpaperModeId != null}, " +
            "captureHeld=$wallpaperCaptureHeld, pending=${pendingAnnouncement != null}, " +
            "doNotDisturbOn=$doNotDisturbOn)"
}

data class ModeLifecycleTransition(
    val state: ModeLifecycleState,
    val effects: List<ModeLifecycleEffect>,
    val active: ActiveMode,
)

object ModeLifecycle {
    const val HELD_TAG_WINDOW_MS: Long = 1_500L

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
                state = validated(state.copy(nfcActiveModeId = null), usable),
                modes = usable,
                manualModeId = manualModeId,
                day = day,
                minute = minute,
                leadingEffects = listOf(ModeLifecycleEffect.RescheduleBoundaryAlarm),
                announceChange = state.evaluated,
                flushPending = false,
            )

            is ModeLifecycleEvent.DoNotDisturbChanged -> evaluate(
                state = state.copy(nfcActiveModeId = null, doNotDisturbOn = event.on),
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
                state = ModeLifecycleState(foreground = state.foreground, doNotDisturbOn = state.doNotDisturbOn),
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
        if (!state.foreground) return ModeLifecycleTransition(state, emptyList(), active)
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
            doNotDisturbOn = state.doNotDisturbOn,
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
