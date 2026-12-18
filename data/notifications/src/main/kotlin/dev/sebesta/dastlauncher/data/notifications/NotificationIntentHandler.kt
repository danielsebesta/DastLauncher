package dev.sebesta.dastlauncher.data.notifications

import android.app.ActivityOptions
import android.app.PendingIntent
import android.app.RemoteInput
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.service.notification.NotificationListenerService
import androidx.annotation.RequiresApi

/**
 * Fires a stored notification intent and cancels notifications for the store.
 *
 * The listener service registers itself: cancelling only works through that service, while firing a
 * `PendingIntent` would work from anywhere in the process. Keeping both behind this seam lets tests record the
 * calls instead of starting real activities. Nothing here is written anywhere.
 */
internal interface NotificationIntentHandler {
    /** Sends [intent]. False when the system refused it, so the caller can fall back to opening the app. */
    fun fire(intent: PendingIntent): Boolean

    /**
     * Sends [intent] with [text] packed under [remoteInput]'s result key. False when the system refused it, so
     * the caller keeps the typed text for a retry. The text is never stored or printed.
     */
    fun fireReply(intent: PendingIntent, remoteInput: RemoteInput, text: CharSequence): Boolean = false

    fun cancel(key: String)

    fun cancelAll(keys: List<String>)
}

/**
 * The handler the listener service registers while it runs, and the store asks for what it needs.
 *
 * Cancelling goes through the service; a stale registration is dropped by identity so a dying service cannot
 * unregister a newer one.
 */
internal class NotificationIntentHandlerRegistration {
    private val lock = Any()
    private var handler: NotificationIntentHandler? = null

    fun register(handler: NotificationIntentHandler) = synchronized(lock) {
        this.handler = handler
    }

    // The identity check and the clear are one step: a dying service must not wipe a newer registration that
    // landed between them.
    fun unregister(handler: NotificationIntentHandler) = synchronized(lock) {
        if (this.handler === handler) this.handler = null
    }

    fun current(): NotificationIntentHandler? = synchronized(lock) { handler }
}

/** The production handler: fires through [firePendingIntent] and cancels through the listener service. */
internal class ListenerNotificationIntentHandler(
    private val service: NotificationListenerService,
) : NotificationIntentHandler {
    override fun fire(intent: PendingIntent): Boolean = firePendingIntent(intent)

    override fun fireReply(intent: PendingIntent, remoteInput: RemoteInput, text: CharSequence): Boolean =
        firePendingIntentReply(service, intent, remoteInput, text)

    // Cancelling through a listener the system has just unbound can be refused; the local record is dropped by
    // the caller either way, and the next snapshot reconciles what is really still posted.
    override fun cancel(key: String) {
        try {
            service.cancelNotification(key)
        } catch (_: SecurityException) {
            // Access went away meanwhile; nothing to cancel through.
        }
    }

    /** Only the given keys of one app go away; cancelling every notification would clear other apps too. */
    override fun cancelAll(keys: List<String>) {
        if (keys.isEmpty()) return
        try {
            service.cancelNotifications(keys.toTypedArray())
        } catch (_: SecurityException) {
            // Access went away meanwhile; nothing to cancel through.
        }
    }
}

/**
 * Sends one notification intent, lending the launcher's foreground start privilege on Android 14 and later so the
 * owning app opens cleanly (spec §2.5 rule 22). A refused intent is not an error worth a message: the caller
 * falls back to launching the app (spec §2.3 rule 17), and nothing about the notification is printed.
 */
internal fun firePendingIntent(intent: PendingIntent): Boolean = try {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
        intent.send(backgroundActivityOptions())
    } else {
        intent.send()
    }
    true
} catch (_: PendingIntent.CanceledException) {
    // The notification was taken back meanwhile; the caller falls back to the app.
    false
} catch (_: SecurityException) {
    // The owning app refused the start; the caller falls back to the app.
    false
} catch (_: ActivityNotFoundException) {
    // The intent's target is gone; the caller falls back to the app.
    false
}

/**
 * The fill-in intent that carries one typed reply under [remoteInput]'s result key, packed the way the system
 * reads it back (spec §2.5 rule 23). The text goes only into this intent; nothing here is written or printed.
 */
internal fun replyFillInIntent(remoteInput: RemoteInput, text: CharSequence): Intent {
    val results = Bundle().apply { putCharSequence(remoteInput.resultKey, text) }
    return Intent().also { RemoteInput.addResultsToIntent(arrayOf(remoteInput), it, results) }
}

/**
 * Sends one reply through its action's intent, lending the same foreground start privilege as
 * [firePendingIntent]. A refused intent keeps the caller's draft: the caller reports the failure, and nothing
 * about the notification or the text is printed.
 */
internal fun firePendingIntentReply(
    context: Context,
    intent: PendingIntent,
    remoteInput: RemoteInput,
    text: CharSequence,
): Boolean = try {
    val fillIn = replyFillInIntent(remoteInput, text)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
        intent.send(context, 0, fillIn, null, null, context.packageName, backgroundActivityOptions())
    } else {
        intent.send(context, 0, fillIn, null, null)
    }
    true
} catch (_: PendingIntent.CanceledException) {
    false
} catch (_: SecurityException) {
    false
} catch (_: ActivityNotFoundException) {
    false
}

@RequiresApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
private fun backgroundActivityOptions(): Bundle? = ActivityOptions.makeBasic()
    .setPendingIntentBackgroundActivityStartMode(ActivityOptions.MODE_BACKGROUND_ACTIVITY_START_ALLOWED)
    .toBundle()
