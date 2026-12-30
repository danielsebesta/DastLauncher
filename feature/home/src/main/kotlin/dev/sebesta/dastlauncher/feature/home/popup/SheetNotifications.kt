package dev.sebesta.dastlauncher.feature.home.popup

import dev.sebesta.dastlauncher.core.model.NoticeRuleChange
import dev.sebesta.dastlauncher.core.model.NoticeSnooze
import dev.sebesta.dastlauncher.data.notifications.NotificationAppKey
import dev.sebesta.dastlauncher.data.notifications.model.ProgressReport
import dev.sebesta.dastlauncher.data.notifications.model.SheetEntry
import dev.sebesta.dastlauncher.feature.apppopup.RowChronometer
import dev.sebesta.dastlauncher.feature.apppopup.RowConversation
import dev.sebesta.dastlauncher.feature.apppopup.RowMessage
import dev.sebesta.dastlauncher.feature.apppopup.RowNotification
import dev.sebesta.dastlauncher.feature.apppopup.RowNotificationAction
import dev.sebesta.dastlauncher.feature.apppopup.RowNotificationLine
import dev.sebesta.dastlauncher.feature.apppopup.RowNotificationReply
import dev.sebesta.dastlauncher.feature.apppopup.RowNotificationsSource
import dev.sebesta.dastlauncher.feature.apppopup.RowProgress
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import dev.sebesta.dastlauncher.data.notifications.RowNotificationsSource as NotificationStoreSource

internal class SheetNotifications(private val store: NotificationStoreSource) : RowNotificationsSource {
    override fun notifications(packageName: String, profileSerial: Long): Flow<List<RowNotification>> =
        store.sheets.map { sheets ->
            val sheet = sheets[NotificationAppKey(packageName, profileSerial)] ?: return@map emptyList()
            sheet.primary.map { it.toCard(silent = false) } + sheet.silent.map { it.toCard(silent = true) }
        }

    override fun snooze(key: String, duration: NoticeSnooze) = store.snooze(key, duration)

    override fun changeRule(change: NoticeRuleChange) = store.changeRule(change)

    override fun open(key: String): Boolean = store.open(key)

    override fun dismiss(key: String) {
        store.dismiss(key)
    }

    override fun dismissAll(keys: List<String>) {
        store.dismissAll(keys)
    }

    override fun perform(key: String, actionId: String): Boolean = store.perform(key, actionId)

    override fun reply(key: String, actionId: String, text: String): Boolean = store.reply(key, actionId, text)
}

private fun SheetEntry.toCard(silent: Boolean): RowNotification = RowNotification(
    key = key,
    title = title,
    options = options,
    body = body,
    postedAtMillis = writtenAtMillis,
    clearable = clearable,
    silent = silent,
    progress = progress?.toRowProgress(),
    actions = actions.map {
        RowNotificationAction(id = it.id, label = it.label, kind = it.kind, opensApp = it.opensApp)
    },
    reply = reply?.let { RowNotificationReply(it.id, it.label, it.choices, it.freeForm, it.editChoices) },
    subject = subject,
    conversation = conversation?.let { chat ->
        RowConversation(
            group = chat.group,
            messages = chat.messages.map { RowMessage(it.sender, it.text, it.sentAtMillis, it.own, it.attachment) },
        )
    },
    lines = lines.map { RowNotificationLine(it.lead, it.text) },
    avatar = avatar,
    image = image,
    account = account,
    status = status,
    chronometer = chronometer?.let { RowChronometer(it.baseMillis, it.countsDown) },
    imageDescription = imageDescription,
    repliesSent = repliesSent,
    attachment = attachment,
)

private fun ProgressReport.toRowProgress(): RowProgress {
    if (indeterminate || max <= 0) return RowProgress()
    return RowProgress(
        fraction = (current.toFloat() / max).coerceIn(0f, 1f),
        segments = segments.map { it.toFloat() / segments.sum() },
        points = points.map { it.toFloat() / max },
    )
}
