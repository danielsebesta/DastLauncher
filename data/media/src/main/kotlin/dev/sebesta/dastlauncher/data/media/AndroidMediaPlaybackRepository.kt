package dev.sebesta.dastlauncher.data.media

import android.content.ComponentName
import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.sebesta.dastlauncher.core.model.AppIndex
import dev.sebesta.dastlauncher.data.apps.AppIndexRepository
import dev.sebesta.dastlauncher.data.apps.SourceBounds
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.time.Duration
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.time.Duration.Companion.milliseconds

@Suppress("TooManyFunctions")
@Singleton
internal class AndroidMediaPlaybackRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val listenerProvider: NotificationListenerProvider,
    private val appIndex: AppIndexRepository,
    private val gateway: MediaSessionGateway,
    private val playerOpener: PlayerOpener,
    private val dismissedPlayers: DismissedPlayersStore,
    @MediaScope private val scope: CoroutineScope,
    private val clock: () -> Instant = Instant::now,
    private val pausedDuration: () -> Duration? = { MediaCardSelector.pausedVisibleDuration },
) : MediaPlaybackRepository {
    private val tracker = SessionTracker(clock, pausedDuration)
    private val profiles = MediaProfileResolver(context)
    private val builder =
        MediaCardBuilder(
            sessionOf = { tracker[it] },
            snapshots = { tracker.values().map { it.toSnapshot() } },
            appLabelOf = profiles::appLabelOf,
            clock = clock,
            pausedDuration = pausedDuration,
        )

    private var watch: AutoCloseable? = null
    private var watchedComponent: ComponentName? = null
    private var expiryJob: Job? = null
    private var savedDismissed: Set<String>? = null

    private val cardFlow = MutableStateFlow<MediaCardContent?>(null)
    override val card: StateFlow<MediaCardContent?> = cardFlow

    init {
        tracker.onChanged = { recompute() }
        scope.launch { appIndex.index.collect { onIndex(it) } }
        scope.launch(start = CoroutineStart.UNDISPATCHED) {
            val stored = dismissedPlayers.read()
            tracker.hiddenPlayers.restore(stored)
            savedDismissed = stored
            refresh()
        }
    }

    override fun refresh() {
        if (savedDismissed == null) return
        val component = listenerProvider.listenerComponent()
        if (component == null) {
            watch?.close()
            watch = null
            watchedComponent = null
            tracker.clear()
            builder.reset()
            recompute()
            return
        }
        if (watchedComponent != component) {
            watch?.close()
            watch = gateway.watch(component) { refresh() }
            watchedComponent = component
        }
        try {
            tracker.sync(gateway.controllers(component), profiles::profileKindOf)
        } catch (_: SecurityException) {
            tracker.clear()
            builder.reset()
        }
        recompute()
    }

    override fun previous() {
        val key = builder.visibleKey ?: return
        tracker[key]?.let { it.controller.transportControls().skipToPrevious() }
    }

    override fun playPause() {
        val state = tracker[builder.visibleKey ?: return] ?: return
        val playing =
            state.playbackState == MediaPlaybackState.Playing ||
                state.playbackState == MediaPlaybackState.Buffering
        val controls = state.controller.transportControls()
        if (playing) controls.pause() else controls.play()
    }

    override fun next() {
        val key = builder.visibleKey ?: return
        tracker[key]?.let { it.controller.transportControls().skipToNext() }
    }

    override fun stop() {
        val key = builder.visibleKey ?: return
        tracker[key]?.let { it.controller.transportControls().stop() }
    }

    override fun seekTo(positionMs: Long) {
        val state = tracker[builder.visibleKey ?: return] ?: return
        if (state.transportActions.supportsSeek) state.controller.transportControls().seekTo(positionMs)
    }

    override fun hideCard() {
        val state = tracker[builder.visibleKey ?: return] ?: return
        tracker.put(state.hiddenByUser())
        recompute()
    }

    override fun dismissCard() {
        val state = tracker[builder.visibleKey ?: return] ?: return
        val transport = state.controller.transportControls()
        if (state.transportActions.canPause()) transport.pause() else transport.stop()
        tracker.put(state.hiddenByUser())
        recompute()
    }

    override fun showCard() {
        tracker.hiddenPlayers.clear()
        tracker.values().firstOrNull { it.locallyHidden }?.let { tracker.put(it.shownAgain()) }
        recompute()
    }

    override fun openSession(sourceBounds: SourceBounds?) {
        tracker[builder.visibleKey ?: return]?.let { playerOpener.open(it, sourceBounds) }
    }

    private fun onIndex(value: AppIndex) {
        profiles.onIndex(value)
        tracker.forgetProfiles { !profiles.isAvailable(it) }
        tracker.values().toList().forEach { state ->
            tracker.put(state.copy(profileKind = profiles.profileKindOf(state.controller.packageName)))
        }
        recompute()
    }

    private fun recompute() {
        cardFlow.value = builder.build(profiles.availability())
        scheduleExpiry()
        saveDismissed()
    }

    private fun saveDismissed() {
        val saved = savedDismissed ?: return
        if (!profiles.isIndexReady()) return
        val dismissed = tracker.hiddenPlayers.storable(tracker.values(), profiles::isListedOutsidePrivateSpace)
        if (dismissed == saved) return
        val added = dismissed - saved
        val removed = saved - dismissed
        savedDismissed = dismissed
        scope.launch(start = CoroutineStart.UNDISPATCHED) {
            if (!dismissedPlayers.change(added, removed)) savedDismissed = savedDismissed.orEmpty() - added + removed
        }
    }

    private fun scheduleExpiry() {
        expiryJob?.cancel()
        val now = clock()
        val duration = pausedDuration() ?: return
        val next =
            tracker.values()
                .mapNotNull { it.pausedAt }
                .map { it.plus(duration) }
                .filter { it.isAfter(now) }
                .minOrNull() ?: return
        expiryJob = scope.launch {
            delay((next.toEpochMilli() - clock().toEpochMilli()).coerceAtLeast(0L).milliseconds)
            refresh()
        }
    }
}
