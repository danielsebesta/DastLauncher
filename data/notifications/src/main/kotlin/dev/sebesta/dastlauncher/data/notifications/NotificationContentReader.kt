package dev.sebesta.dastlauncher.data.notifications

import android.app.Notification
import android.os.Bundle
import android.service.notification.StatusBarNotification
import dev.sebesta.dastlauncher.core.model.NotificationPicture
import dev.sebesta.dastlauncher.core.model.NotificationPictureKind
import dev.sebesta.dastlauncher.data.notifications.inbox.NotificationContent
import dev.sebesta.dastlauncher.data.notifications.model.SheetChronometer
import javax.inject.Inject

internal class NotificationContentReader @Inject constructor(private val progress: NotificationProgressReader) {
    fun read(posted: StatusBarNotification, conversationShortcutId: String? = null): NotificationContent {
        val notification = posted.notification
        val extras = runCatching { notification.extras }.getOrNull()
        val publicExtras = runCatching { notification.publicVersion?.extras }.getOrNull()
        val messages = ConversationReader.messages(posted.key, extras)
        val conversationTitle = extras.text(Notification.EXTRA_CONVERSATION_TITLE)
        return NotificationContent(
            title = titleOf(extras),
            body = bodyOf(notification, extras),
            bigText = extras.text(Notification.EXTRA_BIG_TEXT),
            messages = messages,
            progress = progress.read(notification),
            publicTitle = publicExtras.text(Notification.EXTRA_TITLE),
            publicBody = publicExtras.text(Notification.EXTRA_TEXT),
            conversationTitle = conversationTitle,
            groupConversation = ConversationReader.isGroup(extras, conversationTitle, messages),
            lines = InboxLineReader.read(extras),
            email = notification.category == Notification.CATEGORY_EMAIL,
            largeIcon = pictureOf(posted, NotificationPictureKind.LargeIcon)
                .takeIf { NotificationPictureFinder.largeIconOf(notification) != null },
            account = accountOf(extras),
            status = progress.shortStatus(notification),
            chronometer = chronometerOf(notification, extras),
            imageDescription = NotificationPictureFinder.descriptionOf(extras),
            repliesSent = repliesSentOf(extras),
            conversationIcon = conversationShortcutId?.let {
                NotificationPicture(posted.key, NotificationPictureKind.Conversation, it.hashCode().toLong())
            },
            callerIcon = NotificationCallReader.caller(extras)?.takeIf { it.icon != null }?.let {
                NotificationPicture(
                    posted.key,
                    NotificationPictureKind.Caller,
                    NotificationPictureFinder.personIdentity(it),
                )
            },
            hasOwnLayout = hasOwnLayout(notification),
            writtenAtMillis = messages.lastOrNull()?.sentAtMillis?.takeIf { it > 0L }
                ?: shownTimeOf(notification, extras),
            image = pictureOf(posted, NotificationPictureKind.Image).takeIf {
                NotificationPictureFinder.hasImage(extras)
            },
        )
    }

    private fun titleOf(extras: Bundle?): String =
        extras.text(Notification.EXTRA_TITLE)
            .ifBlank { extras.text(Notification.EXTRA_TITLE_BIG) }
            .ifBlank { NotificationCallReader.caller(extras)?.name?.toString().orEmpty() }

    private fun bodyOf(notification: Notification, extras: Bundle?): String =
        extras.text(Notification.EXTRA_TEXT)
            .ifBlank { extras.text(Notification.EXTRA_SUMMARY_TEXT).takeIf { extras.hasPicture() }.orEmpty() }
            .ifBlank { notification.tickerText?.toString().orEmpty().takeIf { hasOwnLayout(notification) }.orEmpty() }

    private fun Bundle?.hasPicture(): Boolean = this != null && NotificationPictureFinder.hasImage(this)

    private fun accountOf(extras: Bundle?): String =
        extras.text(Notification.EXTRA_SUB_TEXT)
            .ifBlank { extras.text(Notification.EXTRA_SUMMARY_TEXT).takeUnless { extras.hasPicture() }.orEmpty() }
            .ifBlank { NotificationCallReader.verification(extras) }
            .ifBlank { extras.text(Notification.EXTRA_INFO_TEXT) }

    @Suppress("DEPRECATION")
    private fun hasOwnLayout(notification: Notification): Boolean =
        notification.contentView != null || notification.bigContentView != null

    private fun chronometerOf(notification: Notification, extras: Bundle?): SheetChronometer? {
        if (extras?.getBoolean(Notification.EXTRA_SHOW_CHRONOMETER) != true || notification.`when` <= 0L) return null
        return SheetChronometer(
            baseMillis = notification.`when`,
            countsDown = extras.getBoolean(Notification.EXTRA_CHRONOMETER_COUNT_DOWN),
        )
    }

    private fun repliesSentOf(extras: Bundle?): List<String> =
        runCatching { extras?.getCharSequenceArray(Notification.EXTRA_REMOTE_INPUT_HISTORY) }.getOrNull().orEmpty()
            .mapNotNull { reply -> reply?.toString()?.trim()?.takeIf { it.isNotEmpty() } }
            .take(MAX_REPLIES_SENT)
            .reversed()

    private fun shownTimeOf(notification: Notification, extras: Bundle?): Long? =
        notification.`when`.takeIf { it > 0L && extras?.getBoolean(Notification.EXTRA_SHOW_WHEN) == true }

    private fun pictureOf(posted: StatusBarNotification, kind: NotificationPictureKind) =
        NotificationPicture(notificationKey = posted.key, kind = kind, identity = posted.postTime)

    private companion object {
        const val MAX_REPLIES_SENT = 3
    }
}
