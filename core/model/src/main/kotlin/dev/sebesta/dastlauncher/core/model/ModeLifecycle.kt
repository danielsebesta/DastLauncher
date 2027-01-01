package dev.sebesta.dastlauncher.core.model

sealed interface ModeLifecycleEvent {
    data object Foregrounded : ModeLifecycleEvent

    data object Backgrounded : ModeLifecycleEvent

    data class TagDiscovered(val tagId: String, val atMs: Long) : ModeLifecycleEvent

    data object TagModeEnded : ModeLifecycleEvent

    data object BoundaryFired : ModeLifecycleEvent

    data object ModesOrPinChanged : ModeLifecycleEvent

    data object ClockChanged : ModeLifecycleEvent

    data class DoNotDisturbChanged(val on: Boolean) : ModeLifecycleEvent
}

data class ModeLifecycleState(
    val foreground: Boolean = false,
    val nfcActiveModeId: String? = null,
    val lastTagId: String? = null,
    val lastTagAtMs: Long = Long.MIN_VALUE,
    val doNotDisturbOn: Boolean = false,
) {
    override fun toString(): String =
        "ModeLifecycleState(foreground=$foreground, nfcActive=${nfcActiveModeId != null}, " +
            "doNotDisturbOn=$doNotDisturbOn)"
}

data class ModeLifecycleTransition(
    val state: ModeLifecycleState,
    val active: ActiveMode,
    val rescheduleAlarm: Boolean,
)

object ModeLifecycle {
    const val HELD_TAG_WINDOW_MS: Long = 1_500L

    fun transition(
        state: ModeLifecycleState,
        event: ModeLifecycleEvent,
        modes: List<LauncherMode>,
        manualModeId: String?,
        day: Int,
        minute: Int,
    ): ModeLifecycleTransition {
        val usable = modes.take(LauncherMode.MAX_MODES)
        val next = nextState(state, event, usable, manualModeId)
        return ModeLifecycleTransition(
            state = next,
            active = LauncherModes.active(
                modes = usable,
                manualModeId = manualModeId,
                tappedNfcTagId = usable.firstOrNull { it.id == next.nfcActiveModeId }?.nfcTagId,
                day = day,
                minute = minute,
                doNotDisturbOn = next.doNotDisturbOn,
            ),
            rescheduleAlarm = event != ModeLifecycleEvent.Backgrounded && event !is ModeLifecycleEvent.TagDiscovered,
        )
    }

    private fun nextState(
        state: ModeLifecycleState,
        event: ModeLifecycleEvent,
        modes: List<LauncherMode>,
        manualModeId: String?,
    ): ModeLifecycleState = when (event) {
        ModeLifecycleEvent.Foregrounded -> state.copy(foreground = true).withoutUnboundTagMode(modes)

        ModeLifecycleEvent.Backgrounded -> state.copy(foreground = false)

        is ModeLifecycleEvent.TagDiscovered -> afterTag(state, event, modes, manualModeId)

        ModeLifecycleEvent.TagModeEnded,
        ModeLifecycleEvent.BoundaryFired,
        ModeLifecycleEvent.ClockChanged,
        -> state.copy(nfcActiveModeId = null)

        ModeLifecycleEvent.ModesOrPinChanged ->
            if (manualModeId != null) state.copy(nfcActiveModeId = null) else state.withoutUnboundTagMode(modes)

        is ModeLifecycleEvent.DoNotDisturbChanged -> state.copy(nfcActiveModeId = null, doNotDisturbOn = event.on)
    }

    private fun afterTag(
        state: ModeLifecycleState,
        event: ModeLifecycleEvent.TagDiscovered,
        modes: List<LauncherMode>,
        manualModeId: String?,
    ): ModeLifecycleState {
        val held = event.tagId == state.lastTagId && event.atMs - state.lastTagAtMs in 0 until HELD_TAG_WINDOW_MS
        if (!state.foreground || held) return state
        val recorded = state.copy(lastTagId = event.tagId, lastTagAtMs = event.atMs)
        return when (val result = ModeTriggers.onNfcTap(modes, manualModeId, state.nfcActiveModeId, event.tagId)) {
            is NfcTapResult.Activate -> recorded.copy(nfcActiveModeId = result.modeId)
            NfcTapResult.ReturnToAutomatic -> recorded.copy(nfcActiveModeId = null)
            is NfcTapResult.KeptManualPin, NfcTapResult.UnknownTag -> recorded
        }
    }

    private fun ModeLifecycleState.withoutUnboundTagMode(modes: List<LauncherMode>): ModeLifecycleState {
        val stillBound = modes.any { it.id == nfcActiveModeId && it.nfcTagId != null }
        return if (stillBound) this else copy(nfcActiveModeId = null)
    }
}
