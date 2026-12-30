package dev.sebesta.dastlauncher.data.notifications

import android.app.ActivityOptions
import android.app.Notification
import android.app.PendingIntent
import android.app.RemoteInput
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.LauncherApps
import android.graphics.drawable.Drawable
import android.os.Build
import android.os.Bundle
import android.service.notification.NotificationListenerService
import androidx.annotation.RequiresApi
import dev.sebesta.dastlauncher.data.notifications.inbox.IncomingReplyAction
import javax.inject.Inject
import javax.inject.Singleton

internal interface NotificationIntentHandler {
    fun fire(intent: PendingIntent): Boolean

    fun fireReply(reply: IncomingReplyAction, text: String): Boolean = false

    fun active(key: String): Notification? = null

    fun conversationIcon(key: String): Drawable? = null

    fun snooze(key: String, durationMillis: Long) = Unit

    fun cancel(key: String)

    fun cancelAll(keys: List<String>)
}

@Singleton
internal class NotificationIntentHandlerRegistration @Inject constructor() {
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

    override fun fireReply(reply: IncomingReplyAction, text: String): Boolean =
        firePendingIntentReply(service, reply, text)

    override fun active(key: String): Notification? =
        runCatching { service.getActiveNotifications(arrayOf(key)) }.getOrNull()?.firstOrNull()?.notification

    override fun conversationIcon(key: String): Drawable? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return null
        return runCatching {
            val ranking = NotificationListenerService.Ranking()
            service.currentRanking.getRanking(key, ranking)
            ranking.conversationShortcutInfo?.let { shortcut ->
                service.getSystemService(LauncherApps::class.java).getShortcutIconDrawable(shortcut, 0)
            }
        }.getOrNull()
    }

    override fun snooze(key: String, durationMillis: Long) {
        runCatching { service.snoozeNotification(key, durationMillis) }
    }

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

internal fun replyFillInIntent(reply: IncomingReplyAction, text: String): Intent {
    val remoteInput = reply.remoteInput
    val results = Bundle().apply { putCharSequence(remoteInput.resultKey, text) }
    return Intent().also {
        RemoteInput.addResultsToIntent(arrayOf(remoteInput), it, results)
        RemoteInput.setResultsSource(
            it,
            if (text in reply.choices) RemoteInput.SOURCE_CHOICE else RemoteInput.SOURCE_FREE_FORM_INPUT,
        )
    }
}

internal fun firePendingIntentReply(
    context: Context,
    reply: IncomingReplyAction,
    text: String,
): Boolean = try {
    val intent = reply.intent
    val fillIn = replyFillInIntent(reply, text)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
        intent.send(context, 0, fillIn, null, null, null, backgroundActivityOptions())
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
