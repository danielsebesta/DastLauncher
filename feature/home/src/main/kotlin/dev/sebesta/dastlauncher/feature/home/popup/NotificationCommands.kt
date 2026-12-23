package dev.sebesta.dastlauncher.feature.home.popup

import dev.sebesta.dastlauncher.core.designsystem.theme.Durations
import dev.sebesta.dastlauncher.feature.apppopup.AppPopupEvent
import dev.sebesta.dastlauncher.feature.apppopup.ReplyStatus
import dev.sebesta.dastlauncher.feature.apppopup.RowNotification
import dev.sebesta.dastlauncher.feature.apppopup.RowNotificationsSource
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.yield

internal class NotificationCommands(
    private val source: RowNotificationsSource,
    private val scope: CoroutineScope,
    private val onReply: (key: String, status: ReplyStatus?) -> Unit,
    private val onPerformed: (key: String, actionId: String?) -> Unit,
) {
    private val replying = mutableSetOf<String>()
    private val performing = mutableSetOf<String>()

    fun reply(event: AppPopupEvent.ReplyNotification) {
        val key = event.key
        if (!replying.add(key)) return
        onReply(key, ReplyStatus.Sending)
        scope.launch {
            yield()
            val sent = runCatching { source.reply(key, event.actionId, event.text) }.getOrDefault(false)
            onReply(key, if (sent) ReplyStatus.Sent else ReplyStatus.Failed)
            if (sent) {
                delay(Durations.Confirmation)
                onReply(key, null)
            }
            replying -= key
        }
    }

    fun perform(event: AppPopupEvent.NotificationAction): Boolean {
        val key = event.key
        if (key in performing) return true
        val done = runCatching { source.perform(key, event.actionId) }.getOrDefault(false)
        if (!done) return false
        performing += key
        onPerformed(key, event.actionId)
        scope.launch {
            delay(Durations.Confirmation)
            onPerformed(key, null)
            performing -= key
        }
        return true
    }
}

internal fun <V : Any> Map<String, V>.updated(key: String, value: V?): Map<String, V> =
    if (value == null) this - key else this + (key to value)

internal fun List<RowNotification>.opensApp(event: AppPopupEvent.NotificationAction): Boolean =
    firstOrNull { it.key == event.key }?.actions?.firstOrNull { it.id == event.actionId }?.opensApp == true
