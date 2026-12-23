package dev.sebesta.dastlauncher.data.notifications

import android.app.Notification
import android.app.Person
import android.graphics.Bitmap
import android.graphics.drawable.Icon
import android.net.Uri
import android.os.Build
import android.os.Bundle
import dev.sebesta.dastlauncher.core.model.MessageAttachment
import dev.sebesta.dastlauncher.core.model.NotificationPicture
import dev.sebesta.dastlauncher.core.model.NotificationPictureKind

internal object NotificationPictureFinder {
    fun find(notification: Notification, picture: NotificationPicture): Icon? = when (picture.kind) {
        NotificationPictureKind.LargeIcon -> largeIconOf(notification)

        NotificationPictureKind.Image -> imageOf(notification.extras)

        NotificationPictureKind.Caller -> NotificationCallReader.caller(notification.extras)?.icon

        NotificationPictureKind.Conversation -> null

        NotificationPictureKind.Sender ->
            messageBundles(notification.extras)
                .mapNotNull { it.parcelable<Person>(MESSAGE_PERSON) }
                .lastOrNull { it.icon != null && personIdentity(it) == picture.identity }
                ?.icon
    }

    fun imageOf(extras: Bundle?): Icon? {
        if (extras == null) return null
        val icon = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            extras.parcelable<Icon>(Notification.EXTRA_PICTURE_ICON)
        } else {
            null
        }
        return icon
            ?: extras.parcelable<Bitmap>(Notification.EXTRA_PICTURE)?.let(Icon::createWithBitmap)
            ?: latestImageUri(extras)?.let(Icon::createWithContentUri)
    }

    fun hasImage(extras: Bundle?): Boolean = when {
        extras == null -> false
        extras.containsKey(Notification.EXTRA_PICTURE) -> true
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && extras.containsKey(Notification.EXTRA_PICTURE_ICON) -> true
        else -> latestImageUri(extras) != null
    }

    fun descriptionOf(extras: Bundle?): String =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            extras.text(Notification.EXTRA_PICTURE_CONTENT_DESCRIPTION)
        } else {
            ""
        }

    fun largeIconOf(notification: Notification): Icon? = runCatching { notification.getLargeIcon() }.getOrNull()

    private fun latestImageUri(extras: Bundle): Uri? = messageBundles(extras).takeLast(RECENT_MESSAGES)
        .lastOrNull { attachmentOf(it) == MessageAttachment.Image }
        ?.parcelable<Uri>(MESSAGE_URI)

    fun attachmentOf(message: Bundle): MessageAttachment? {
        val type = message.getString(MESSAGE_TYPE) ?: return null
        return when {
            message.parcelable<Uri>(MESSAGE_URI) == null -> null
            type.startsWith(IMAGE_TYPE_PREFIX) -> MessageAttachment.Image
            type.startsWith(AUDIO_TYPE_PREFIX) -> MessageAttachment.Audio
            else -> MessageAttachment.Other
        }
    }

    fun messageBundles(extras: Bundle?): List<Bundle> =
        runCatching {
            @Suppress("DEPRECATION")
            extras?.getParcelableArray(Notification.EXTRA_MESSAGES)
        }.getOrNull().orEmpty().filterIsInstance<Bundle>()

    fun personIdentity(person: Person): Long =
        (person.key ?: person.uri ?: person.name?.toString()).orEmpty().hashCode().toLong()

    const val MESSAGE_PERSON = "sender_person"
    private const val MESSAGE_TYPE = "type"
    private const val MESSAGE_URI = "uri"
    private const val IMAGE_TYPE_PREFIX = "image/"
    private const val AUDIO_TYPE_PREFIX = "audio/"
    private const val RECENT_MESSAGES = 3
}
