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

internal interface NotificationIntentHandler {
    fun fire(intent: PendingIntent): Boolean

    fun fireReply(intent: PendingIntent, remoteInput: RemoteInput, text: CharSequence): Boolean = false

    fun cancel(key: String)

    fun cancelAll(keys: List<String>)
}

internal class NotificationIntentHandlerRegistration {
    private val lock = Any()
    private var handler: NotificationIntentHandler? = null

    fun register(handler: NotificationIntentHandler) = synchronized(lock) {
        this.handler = handler
    }

    fun unregister(handler: NotificationIntentHandler) = synchronized(lock) {
        if (this.handler === handler) this.handler = null
    }

    fun current(): NotificationIntentHandler? = synchronized(lock) { handler }
}

internal class ListenerNotificationIntentHandler(
    private val service: NotificationListenerService,
) : NotificationIntentHandler {
    override fun fire(intent: PendingIntent): Boolean = firePendingIntent(intent)

    override fun fireReply(intent: PendingIntent, remoteInput: RemoteInput, text: CharSequence): Boolean =
        firePendingIntentReply(service, intent, remoteInput, text)

    override fun cancel(key: String) {
        try {
            service.cancelNotification(key)
        } catch (_: SecurityException) {
        }
    }

    override fun cancelAll(keys: List<String>) {
        if (keys.isEmpty()) return
        try {
            service.cancelNotifications(keys.toTypedArray())
        } catch (_: SecurityException) {
        }
    }
}

internal fun firePendingIntent(intent: PendingIntent): Boolean = try {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
        intent.send(backgroundActivityOptions())
    } else {
        intent.send()
    }
    true
} catch (_: PendingIntent.CanceledException) {
    false
} catch (_: SecurityException) {
    false
} catch (_: ActivityNotFoundException) {
    false
}

internal fun replyFillInIntent(remoteInput: RemoteInput, text: CharSequence): Intent {
    val results = Bundle().apply { putCharSequence(remoteInput.resultKey, text) }
    return Intent().also { RemoteInput.addResultsToIntent(arrayOf(remoteInput), it, results) }
}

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
