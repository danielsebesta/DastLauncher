package dev.sebesta.dastlauncher.data.media

import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.sebesta.dastlauncher.core.model.AppIndex
import dev.sebesta.dastlauncher.data.apps.AppIndexRepository
import kotlinx.coroutines.CoroutineScope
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

    private val cardFlow = MutableStateFlow<MediaCardContent?>(null)
    override val card: StateFlow<MediaCardContent?> = cardFlow

    init {
        tracker.onChanged = { recompute() }
        scope.launch { appIndex.index.collect { onIndex(it) } }
        refresh()
    }

    override fun refresh() {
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
        if (state.seekable) state.controller.transportControls().seekTo(positionMs.coerceAtLeast(0L))
    }

    override fun hideCard() {
        val state = tracker[builder.visibleKey ?: return] ?: return
        tracker.put(state.copy(locallyHidden = true, hiddenTrack = state.track))
        recompute()
    }

    override fun dismissCard() {
        val state = tracker[builder.visibleKey ?: return] ?: return
        val transport = state.controller.transportControls()
        transport.pause()
        transport.stop()
        tracker.put(state.copy(locallyHidden = true, hiddenTrack = state.track))
        recompute()
    }

    override fun showCard() {
        val hidden = tracker.values().firstOrNull { it.locallyHidden } ?: return
        tracker.put(hidden.copy(locallyHidden = false, hiddenTrack = null))
        recompute()
    }

    override fun openSession() {
        val controller = tracker[builder.visibleKey ?: return]?.controller ?: return
        val activity = controller.sessionActivity()
        if (activity != null) {
            try {
                activity.send()
                return
            } catch (_: android.app.PendingIntent.CanceledException) {
            }
        }
        val launch = context.packageManager.getLaunchIntentForPackage(controller.packageName) ?: return
        try {
            context.startActivity(launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (_: ActivityNotFoundException) {
        }
    }

    override fun stepSession() {
        builder.step()
        recompute()
    }

    private fun onIndex(value: AppIndex) {
        profiles.onIndex(value)
        tracker.keys()
            .filter { key -> tracker[key]?.profileKind?.let { !profiles.isAvailable(it) } == true }
            .forEach(tracker::remove)
        tracker.keys().toList().forEach { key ->
            tracker[key]?.let { state ->
                tracker.put(state.copy(profileKind = profiles.profileKindOf(state.controller.packageName)))
            }
        }
        recompute()
    }

    private fun recompute() {
        cardFlow.value = builder.build(profiles.availability())
        scheduleExpiry()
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
