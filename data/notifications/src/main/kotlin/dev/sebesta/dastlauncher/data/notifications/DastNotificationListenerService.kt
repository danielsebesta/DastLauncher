/*
 * Copyright (c) 2026 roufsyed, the author of Slate Launcher (MIT)
 * Copyright (c) 2024 Vaibhav Lakhera, the author of Minimo Launcher (MIT)
 *
 * Modified by DastLauncher contributors, 2026: rewritten as a Hilt-injected listener over DastLauncher's in-memory
 * inbox. The rebuild on a worker thread, the full resync on every callback and the listener lifecycle handling are
 * adapted from Slate's SlateNotificationService; the injected notifier and the profile-keyed bookkeeping are adapted
 * from Minimo's LauncherNotificationListenerService.
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */
package dev.sebesta.dastlauncher.data.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.UserHandle
import android.os.UserManager
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import androidx.core.content.ContextCompat
import dagger.hilt.android.AndroidEntryPoint
import dev.sebesta.dastlauncher.data.notifications.inbox.IncomingNotification
import dev.sebesta.dastlauncher.data.notifications.inbox.InterruptionFilter
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.RejectedExecutionException
import javax.inject.Inject

/**
 * Reads notifications for the launcher. The system binds it once the user allows notification access.
 *
 * Every callback rebuilds the whole set instead of adding and removing single records: an app can re-post a key on a
 * quieter channel, the user can silence a channel, and Do Not Disturb can start while the launcher is open, and only a
 * rebuild sees those. The rebuild runs off the main thread because the callbacks arrive on it and
 * `getActiveNotifications` is a binder round trip.
 */
@AndroidEntryPoint
class DastNotificationListenerService : NotificationListenerService() {
    @Inject internal lateinit var notifications: InMemoryRowNotificationsSource

    @Inject internal lateinit var mapper: StatusBarNotificationMapper

    private val worker: ExecutorService = Executors.newSingleThreadExecutor()

    private var intentHandler: NotificationIntentHandler? = null

    private val rebuilds = RebuildCoalescer()

    /**
     * Guards [accepting] together with publishing a snapshot, so a rebuild that was already reading when access
     * was revoked (or the service destroyed) cannot put the cleared rows back afterwards.
     */
    private val lifecycleLock = Any()
    private var accepting = false

    /** A locked Private Space or paused profile must lose its rows at once, not on the next removal callback. */
    private inner class ProfileUnavailableReceiver : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            val user = userOf(intent)
            val serial = user?.let { runCatching { userManager().getSerialNumberForUser(it) }.getOrNull() }
            if (serial != null) {
                notifications.setProfileAvailable(serial, available = false)
            } else {
                resync()
            }
        }

        private fun userManager(): UserManager = getSystemService(UserManager::class.java)

        private fun userOf(intent: Intent): UserHandle? =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                intent.getParcelableExtra(Intent.EXTRA_USER, UserHandle::class.java)
            } else {
                @Suppress("DEPRECATION")
                intent.getParcelableExtra(Intent.EXTRA_USER) as? UserHandle
            }
    }

    private val profileUnavailable = ProfileUnavailableReceiver()

    override fun onCreate() {
        super.onCreate()
        val filter = IntentFilter().apply {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM) {
                addAction(Intent.ACTION_PROFILE_UNAVAILABLE)
            }
            addAction(Intent.ACTION_MANAGED_PROFILE_UNAVAILABLE)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                addAction(Intent.ACTION_PROFILE_INACCESSIBLE)
            }
        }
        // The system reaches protected broadcasts on a not-exported receiver too.
        ContextCompat.registerReceiver(this, profileUnavailable, filter, ContextCompat.RECEIVER_NOT_EXPORTED)
        // Cancelling goes through this service; the store asks the handler instead of holding the service itself.
        intentHandler = ListenerNotificationIntentHandler(this).also { notifications.intentHandlers.register(it) }
    }

    /** A full snapshot replaces whatever was in memory, so a missed callback cannot leave a stale record (rule 6). */
    override fun onListenerConnected() {
        synchronized(lifecycleLock) { accepting = true }
        resync()
    }

    override fun onListenerDisconnected() {
        synchronized(lifecycleLock) {
            accepting = false
            notifications.clear()
        }
    }

    /** Do Not Disturb starting or ending changes which rows may show, even when nothing is posted or removed. */
    override fun onInterruptionFilterChanged(interruptionFilter: Int) = resync()

    override fun onNotificationPosted(sbn: StatusBarNotification?) = resync()

    override fun onNotificationRemoved(sbn: StatusBarNotification?) = resync()

    /** Ranking changes without a post or a removal: a channel turned silent, or Do Not Disturb starting. */
    override fun onNotificationRankingUpdate(rankingMap: RankingMap?) = resync()

    override fun onDestroy() {
        synchronized(lifecycleLock) {
            accepting = false
            notifications.clear()
        }
        intentHandler?.let { notifications.intentHandlers.unregister(it) }
        try {
            unregisterReceiver(profileUnavailable)
        } catch (_: IllegalArgumentException) {
            // Already unregistered; the service is going away either way.
        }
        worker.shutdownNow()
        super.onDestroy()
    }

    /** Queues a rebuild; callbacks during a pass fold into at most one more, and the worker only refuses a drained
     * queue while the service is tearing down. */
    // The catch rethrows, so nothing is swallowed: [readActive] already absorbs the read failures, and this only
    // releases the queue when something like an Error escapes, so a later callback can still drain.
    @Suppress("TooGenericExceptionCaught")
    private fun resync() {
        if (!rebuilds.offer()) return
        try {
            worker.execute {
                try {
                    do {
                        readActive()
                    } while (rebuilds.passDone())
                    // No reset here: passDone already released the queue, and a callback that arrived in between
                    // owns the next drain; resetting would clear its state and defeat the coalescing.
                } catch (failure: Throwable) {
                    rebuilds.reset()
                    throw failure
                }
            }
        } catch (_: RejectedExecutionException) {
            // The service is going away, and the next start reads a fresh snapshot anyway.
            rebuilds.reset()
        }
    }

    private fun readActive() {
        try {
            val active = runCatching { activeNotifications }.getOrNull() ?: return
            val ranking = runCatching { currentRanking }.getOrNull()
            val filter = runCatching { currentInterruptionFilter }.getOrNull()?.let(::interruptionFilterOf)
                ?: InterruptionFilter.ALL
            val scratch = Ranking()
            val records = active.asList().mapActiveOrSkippingFailures { posted ->
                val ranked = ranking != null && ranking.getRanking(posted.key, scratch)
                mapper.map(
                    notification = posted,
                    importance = notificationImportanceOf(scratch.importance.takeIf { ranked }),
                    matchesInterruptionFilter = !ranked || scratch.matchesInterruptionFilter(),
                )
            }
            synchronized(lifecycleLock) {
                if (accepting) notifications.replaceAll(records, filter)
            }
        } catch (_: Exception) {
            // The last good snapshot stays; the next callback tries the read again.
        }
    }
}

/**
 * Maps every notification the system reported, dropping the ones whose content cannot be read: a `Parcelable` extra of
 * a class this build cannot load, or a profile the system refuses to describe, throws while it is read. The rebuild
 * runs on a worker with no handler, so one such notification would take the process down with every other row.
 */
internal fun List<StatusBarNotification>.mapActiveOrSkippingFailures(
    map: (StatusBarNotification) -> IncomingNotification,
): List<IncomingNotification> = mapNotNull { posted -> runCatching { map(posted) }.getOrNull() }
