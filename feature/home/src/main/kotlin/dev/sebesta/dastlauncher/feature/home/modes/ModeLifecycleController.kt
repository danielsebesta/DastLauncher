package dev.sebesta.dastlauncher.feature.home.modes

import android.content.Context
import android.os.SystemClock
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.sebesta.dastlauncher.core.common.DoNotDisturbSource
import dev.sebesta.dastlauncher.core.model.ActiveMode
import dev.sebesta.dastlauncher.core.model.LauncherMode
import dev.sebesta.dastlauncher.core.model.LauncherModes
import dev.sebesta.dastlauncher.core.model.ModeActivation
import dev.sebesta.dastlauncher.core.model.ModeLifecycle
import dev.sebesta.dastlauncher.core.model.ModeLifecycleEvent
import dev.sebesta.dastlauncher.core.model.ModeLifecycleState
import dev.sebesta.dastlauncher.data.library.ActiveFocusMode
import dev.sebesta.dastlauncher.data.library.ModesStore
import dev.sebesta.dastlauncher.data.library.ModesUnderDoNotDisturb
import dev.sebesta.dastlauncher.data.library.withDoNotDisturb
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
import java.time.LocalDateTime
import java.time.temporal.ChronoField
import java.util.concurrent.atomic.AtomicBoolean
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ModeLifecycleController @Inject constructor(
    @ApplicationContext private val context: Context,
    modesStore: ModesStore,
    private val overrideStore: ModesOverrideStore,
    doNotDisturb: DoNotDisturbSource,
) : ActiveFocusMode {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val lock = Mutex()

    private val triggers = modesStore.modes.withDoNotDisturb(doNotDisturb.doNotDisturbOn)
        .combine(overrideStore.manualModeId) { under, manual -> under to manual }

    private val started = AtomicBoolean()
    private var snapshotLoaded = false
    private val pendingEvents = mutableListOf<ModeLifecycleEvent>()
    private var state = ModeLifecycleState()
    private var modes: List<LauncherMode> = emptyList()
    private var manualModeId: String? = null

    private val focus = MutableStateFlow<LauncherMode?>(null)
    override val mode: StateFlow<LauncherMode?>
        get() {
            start()
            return focus.asStateFlow()
        }

    private val _tagModeId = MutableStateFlow<String?>(null)
    override val tagModeId: StateFlow<String?> = _tagModeId.asStateFlow()

    private val _activeMode = MutableStateFlow(ActiveMode(null, ModeActivation.None))

    val activeMode: StateFlow<ActiveMode> = _activeMode.asStateFlow()

    private val _waitsForTags = MutableStateFlow(false)

    val waitsForTags: StateFlow<Boolean> = _waitsForTags.asStateFlow()

    private val _boundaryFired = MutableSharedFlow<Unit>(extraBufferCapacity = 1)

    val boundaryFired: SharedFlow<Unit> = _boundaryFired.asSharedFlow()

    fun start() {
        if (!started.compareAndSet(false, true)) return
        scope.launch { triggers.collect { (under, manual) -> onTriggersChanged(under, manual) } }
    }

    fun onForegrounded() {
        start()
        scope.launch { dispatch(ModeLifecycleEvent.Foregrounded) }
    }

    fun onBackgrounded() {
        scope.launch { dispatch(ModeLifecycleEvent.Backgrounded) }
    }

    fun onTagDiscovered(tagId: String) {
        val atMs = SystemClock.elapsedRealtime()
        scope.launch {
            dispatch(ModeLifecycleEvent.TagDiscovered(tagId, atMs))
            val startsMode = modes.any { it.nfcTagId == tagId }
            if (startsMode && manualModeId == LauncherModes.NO_MODE) overrideStore.setManualModeId(null)
        }
    }

    override fun endTagMode() {
        scope.launch { dispatch(ModeLifecycleEvent.TagModeEnded) }
    }

    suspend fun handleBoundaryFired() {
        start()
        val (under, manual) = triggers.first()
        onTriggersChanged(under, manual)
        dispatch(ModeLifecycleEvent.BoundaryFired)
        _boundaryFired.tryEmit(Unit)
    }

    fun onClockChanged() {
        scope.launch { dispatch(ModeLifecycleEvent.ClockChanged) }
    }

    private suspend fun onTriggersChanged(under: ModesUnderDoNotDisturb, manual: String?) {
        if (under.doNotDisturbOn == state.doNotDisturbOn) {
            dispatch(ModeLifecycleEvent.ModesOrPinChanged, under.modes, manual)
        } else {
            if (snapshotLoaded && under.startsModeOver(manual)) overrideStore.setManualModeId(null)
            dispatch(ModeLifecycleEvent.DoNotDisturbChanged(under.doNotDisturbOn), under.modes, manual)
            _boundaryFired.tryEmit(Unit)
        }
    }

    private fun ModesUnderDoNotDisturb.startsModeOver(manual: String?): Boolean =
        doNotDisturbOn && manual == LauncherModes.NO_MODE && modes.any { it.followsDoNotDisturb }

    private suspend fun dispatch(
        event: ModeLifecycleEvent,
        nextModes: List<LauncherMode>? = null,
        nextManualModeId: String? = null,
        snapshotChanged: Boolean = nextModes != null,
    ) {
        lock.withLock {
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
            _waitsForTags.value = modes.any { it.nfcTagId != null }
        }
        val now = LocalDateTime.now()
        val transition = ModeLifecycle.transition(
            state = state,
            event = event,
            modes = modes,
            manualModeId = manualModeId,
            day = now.dayOfWeek.value,
            minute = now.get(ChronoField.MINUTE_OF_DAY),
        )
        state = transition.state
        _tagModeId.value = transition.state.nfcActiveModeId
        _activeMode.value = transition.active
        focus.value = transition.active.mode
        if (transition.rescheduleAlarm) ModeBoundaryAlarm.reschedule(context, modes)
    }
}
