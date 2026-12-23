package dev.sebesta.dastlauncher.data.notifications

import android.app.Notification
import android.app.Person
import android.os.Bundle
import android.service.notification.StatusBarNotification
import dev.sebesta.dastlauncher.core.model.NotificationPicture
import dev.sebesta.dastlauncher.core.model.NotificationPictureKind
import dev.sebesta.dastlauncher.data.notifications.inbox.ConversationLine
import dev.sebesta.dastlauncher.data.notifications.inbox.NotificationContent
import dev.sebesta.dastlauncher.data.notifications.model.ProgressReport

internal object NotificationContentReader {
    fun read(posted: StatusBarNotification): NotificationContent {
        val notification = posted.notification
        val extras = runCatching { notification.extras }.getOrNull()
        val publicExtras = runCatching { notification.publicVersion?.extras }.getOrNull()
        val messages = messagesOf(posted.key, extras)
        val conversationTitle = extras.text(Notification.EXTRA_CONVERSATION_TITLE)
        return NotificationContent(
            title = extras.text(Notification.EXTRA_TITLE),
            body = extras.text(Notification.EXTRA_TEXT),
            bigText = extras.text(Notification.EXTRA_BIG_TEXT),
            messages = messages,
            progress = progressOf(extras),
            publicTitle = publicExtras.text(Notification.EXTRA_TITLE),
            publicBody = publicExtras.text(Notification.EXTRA_TEXT),
            conversationTitle = conversationTitle,
            groupConversation = isGroupConversation(extras, conversationTitle, messages),
            lines = InboxLineReader.read(extras),
            email = notification.category == Notification.CATEGORY_EMAIL,
            largeIcon = pictureOf(posted, NotificationPictureKind.LargeIcon)
                .takeIf { NotificationPictureFinder.largeIconOf(notification) != null },
            account = extras.text(Notification.EXTRA_SUB_TEXT),
            writtenAtMillis =
            messages.lastOrNull()?.sentAtMillis?.takeIf { it > 0L } ?: shownTimeOf(notification, extras),
            image = pictureOf(posted, NotificationPictureKind.Image).takeIf {
                NotificationPictureFinder.hasImage(extras)
            },
        )
    }

    private fun shownTimeOf(notification: Notification, extras: Bundle?): Long? =
        notification.`when`.takeIf { it > 0L && extras?.getBoolean(Notification.EXTRA_SHOW_WHEN) == true }

    private fun pictureOf(posted: StatusBarNotification, kind: NotificationPictureKind) =
        NotificationPicture(notificationKey = posted.key, kind = kind, identity = posted.postTime)

    private fun messagesOf(key: String, extras: Bundle?): List<ConversationLine> {
        val user = extras?.parcelable<Person>(Notification.EXTRA_MESSAGING_PERSON)
        return NotificationPictureFinder.messageBundles(extras).mapNotNull { message ->
            runCatching { messageOf(key, message, user) }.getOrNull()
        }
    }

    private fun messageOf(key: String, message: Bundle, user: Person?): ConversationLine? {
        val text = message.getCharSequence(MESSAGE_TEXT)?.toString().orEmpty()
        if (text.isBlank()) return null
        val person = message.parcelable<Person>(NotificationPictureFinder.MESSAGE_PERSON)
        val sender = message.getCharSequence(MESSAGE_SENDER)?.toString().orEmpty()
            .ifEmpty { person?.name?.toString().orEmpty() }
        val avatar = person?.takeIf { it.icon != null }?.let {
            NotificationPicture(key, NotificationPictureKind.Sender, NotificationPictureFinder.personIdentity(it))
        }
        return ConversationLine(
            sender = sender,
            text = text,
            sentAtMillis = message.getLong(MESSAGE_TIME),
            own = isOwn(sender, person, user),
            avatar = avatar,
        )
    }

    private fun isOwn(sender: String, person: Person?, user: Person?): Boolean = when {
        person == null -> sender.isBlank() && user != null
        user == null -> false
        person.key != null || user.key != null -> person.key == user.key
        else -> person.name?.toString() == user.name?.toString() && person.uri == user.uri
    }

    private fun isGroupConversation(
        extras: Bundle?,
        conversationTitle: String,
        messages: List<ConversationLine>,
    ): Boolean = when {
        messages.isEmpty() -> false

        extras?.containsKey(Notification.EXTRA_IS_GROUP_CONVERSATION) == true ->
            extras.getBoolean(Notification.EXTRA_IS_GROUP_CONVERSATION)

        else -> conversationTitle.isNotBlank() && messages.any { !it.own && it.sender != conversationTitle }
    }

    private fun progressOf(extras: Bundle?): ProgressReport? = runCatching {
        val current = extras?.getInt(Notification.EXTRA_PROGRESS, ABSENT_PROGRESS) ?: ABSENT_PROGRESS
        val max = extras?.getInt(Notification.EXTRA_PROGRESS_MAX, 0) ?: 0
        val indeterminate = extras?.getBoolean(Notification.EXTRA_PROGRESS_INDETERMINATE, false) ?: false
        if (current == ABSENT_PROGRESS && max == 0 && !indeterminate) {
            null
        } else {
            ProgressReport(current = current.coerceAtLeast(0), max = max, indeterminate = indeterminate)
        }
    }.getOrNull()

    private fun Bundle?.text(key: String): String =
        this?.let { runCatching { it.getCharSequence(key)?.toString() }.getOrNull() }.orEmpty()

    private const val ABSENT_PROGRESS = -1
    private const val MESSAGE_TEXT = "text"
    private const val MESSAGE_TIME = "time"
    private const val MESSAGE_SENDER = "sender"
}
