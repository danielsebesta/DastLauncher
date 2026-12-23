package dev.sebesta.dastlauncher.data.notifications

import android.app.Notification
import android.app.Person
import android.os.Bundle
import dev.sebesta.dastlauncher.core.model.NotificationPicture
import dev.sebesta.dastlauncher.core.model.NotificationPictureKind
import dev.sebesta.dastlauncher.data.notifications.inbox.ConversationLine

internal object ConversationReader {
    fun messages(key: String, extras: Bundle?): List<ConversationLine> {
        val user = extras?.parcelable<Person>(Notification.EXTRA_MESSAGING_PERSON)
        return NotificationPictureFinder.messageBundles(extras).mapNotNull { message ->
            runCatching { messageOf(key, message, user) }.getOrNull()
        }
    }

    private fun messageOf(key: String, message: Bundle, user: Person?): ConversationLine? {
        val text = message.getCharSequence(MESSAGE_TEXT)?.toString().orEmpty()
        val attachment = NotificationPictureFinder.attachmentOf(message)
        if (text.isBlank() && attachment == null) return null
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
            attachment = attachment,
        )
    }

    private fun isOwn(sender: String, person: Person?, user: Person?): Boolean = when {
        person == null -> sender.isBlank() && user != null
        user == null -> false
        person.key != null || user.key != null -> person.key == user.key
        else -> person.name?.toString() == user.name?.toString() && person.uri == user.uri
    }

    fun isGroup(
        extras: Bundle?,
        conversationTitle: String,
        messages: List<ConversationLine>,
    ): Boolean = when {
        messages.isEmpty() -> false

        extras?.containsKey(Notification.EXTRA_IS_GROUP_CONVERSATION) == true ->
            extras.getBoolean(Notification.EXTRA_IS_GROUP_CONVERSATION)

        else -> conversationTitle.isNotBlank() && messages.any { !it.own && it.sender != conversationTitle }
    }

    private const val MESSAGE_TEXT = "text"
    private const val MESSAGE_TIME = "time"
    private const val MESSAGE_SENDER = "sender"
}
