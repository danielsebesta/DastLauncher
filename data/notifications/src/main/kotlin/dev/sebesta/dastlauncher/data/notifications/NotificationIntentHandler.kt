package dev.sebesta.dastlauncher.data.notifications

import android.app.ActivityOptions
import android.app.PendingIntent
import android.content.ActivityNotFoundException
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
    @Volatile
    private var handler: NotificationIntentHandler? = null

    fun register(handler: NotificationIntentHandler) {
        this.handler = handler
    }

    fun unregister(handler: NotificationIntentHandler) {
        if (this.handler === handler) this.handler = null
    }

    fun current(): NotificationIntentHandler? = handler
}

/** The production handler: fires through [firePendingIntent] and cancels through the listener service. */
internal class ListenerNotificationIntentHandler(
    private val service: NotificationListenerService,
) : NotificationIntentHandler {
    override fun fire(intent: PendingIntent): Boolean = firePendingIntent(intent)

    override fun cancel(key: String) {
        service.cancelNotification(key)
    }

    /** Only the given keys of one app go away; cancelling every notification would clear other apps too. */
    override fun cancelAll(keys: List<String>) {
        if (keys.isNotEmpty()) service.cancelNotifications(keys.toTypedArray())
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

@RequiresApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
private fun backgroundActivityOptions(): Bundle? = ActivityOptions.makeBasic()
    .setPendingIntentBackgroundActivityStartMode(ActivityOptions.MODE_BACKGROUND_ACTIVITY_START_ALLOWED)
    .toBundle()
