package dev.sebesta.dastlauncher.feature.home.popup

import dev.sebesta.dastlauncher.feature.apppopup.ReplyStatus
import dev.sebesta.dastlauncher.feature.apppopup.RowNotificationsSource
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.yield
import kotlin.time.Duration.Companion.milliseconds

internal class NotificationReplies(
    private val source: RowNotificationsSource,
    private val scope: CoroutineScope,
    private val report: (key: String, status: ReplyStatus?) -> Unit,
) {
    fun send(key: String, actionId: String, text: String) {
        report(key, ReplyStatus.Sending)
        scope.launch {
            yield()
            if (source.reply(key, actionId, text)) {
                report(key, ReplyStatus.Sent)
                delay(SentShown)
                report(key, null)
            } else {
                report(key, ReplyStatus.Failed)
            }
        }
    }

    private companion object {
        val SentShown = 1_500.milliseconds
    }
}

internal fun Map<String, ReplyStatus>.updated(key: String, status: ReplyStatus?): Map<String, ReplyStatus> =
    if (status == null) this - key else this + (key to status)
