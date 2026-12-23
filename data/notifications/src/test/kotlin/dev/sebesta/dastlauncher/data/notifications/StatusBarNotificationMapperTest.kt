package dev.sebesta.dastlauncher.data.notifications

import android.app.Notification
import android.app.PendingIntent
import android.app.RemoteInput
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Parcelable
import android.os.Process
import android.os.UserHandle
import android.os.UserManager
import android.service.notification.StatusBarNotification
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.model.AppIndexStatus
import dev.sebesta.dastlauncher.data.notifications.inbox.NotificationImportance
import dev.sebesta.dastlauncher.data.notifications.model.ProfileKind
import dev.sebesta.dastlauncher.data.notifications.notices.NotificationPrivateFacts
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class StatusBarNotificationMapperTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val mapper = StatusBarNotificationMapper(context, FakeAppIndexRepository())

    @Test
    fun `title and body arrive as the row's text`() {
        val mapped = mapped(notification(title = "Anna", body = "On my way"))

        assertEquals("Anna", mapped.content.title)
        assertEquals("On my way", mapped.content.body)
    }

    @Test
    fun `messaging lines arrive as conversation lines`() {
        val mapped = mapped(
            notificationWith { builder ->
                builder.addExtras(
                    Bundle().apply {
                        putParcelableArray(
                            Notification.EXTRA_MESSAGES,
                            arrayOf<Parcelable>(message("Anna", "On my way"), message("Anna", "Two minutes")),
                        )
                    },
                )
            },
        )

        assertEquals(
            listOf("Anna" to "On my way", "Anna" to "Two minutes"),
            mapped.content.messages.map { it.sender to it.text },
        )
    }

    @Test
    fun `the newest posted notification carries its post time`() {
        val mapped = mapped(notification(title = "Anna"), postTime = 4_200L)

        assertEquals(4_200L, mapped.postedAtMillis)
        assertTrue(mapped.key.endsWith("|1|null|10000"))
    }

    @Test
    fun `an ongoing notification is marked ongoing`() {
        val mapped = mapped(notificationWith { it.setOngoing(true) })

        assertTrue(mapped.flags.ongoingEvent)
    }

    @Test
    fun `a group summary is marked as one`() {
        val mapped = mapped(
            notificationWith {
                it.setGroup("chat")
                it.setGroupSummary(true)
            },
        )

        assertTrue(mapped.flags.group?.key.orEmpty().contains("chat"))
        assertTrue(mapped.flags.group?.summary == true)
    }

    @Test
    fun `a secret notification keeps its visibility`() {
        val mapped = mapped(notificationWith { it.setVisibility(Notification.VISIBILITY_SECRET) })

        assertTrue(mapped.flags.secret)
    }

    @Test
    fun `a private notification carries its public version's title`() {
        val publicVersion = notificationWith { it.setContentTitle("New message") }
        val mapped = mapped(
            notificationWith {
                it.setContentTitle("Alice")
                    .setVisibility(Notification.VISIBILITY_PRIVATE)
                    .setPublicVersion(publicVersion)
            },
        )

        assertTrue(mapped.flags.privateVisibility)
        assertEquals("New message", mapped.content.publicTitle)
    }

    @Test
    fun `a public notification is not marked private`() {
        val mapped = mapped(notificationWith { it.setVisibility(Notification.VISIBILITY_PUBLIC) })

        assertFalse(mapped.flags.privateVisibility)
        assertEquals("", mapped.content.publicTitle)
    }

    @Test
    fun `a media notification is marked as media`() {
        val mapped = mapped(
            notificationWith {
                it.addExtras(Bundle().apply { putString(Notification.EXTRA_MEDIA_SESSION, "session") })
            },
        )

        assertTrue(mapped.flags.mediaSession)
    }

    @Test
    fun `progress arrives with its maximum`() {
        val mapped = mapped(
            notificationWith { it.setProgress(100, 40, false) },
        )

        assertEquals(40, mapped.content.progress?.current)
        assertEquals(100, mapped.content.progress?.max)
        assertFalse(mapped.content.progress?.indeterminate == true)
    }

    @Test
    fun `a notification without progress has none`() {
        assertNull(mapped(notification(title = "Anna")).content.progress)
    }

    @Test
    fun `the profile is the poster's own`() {
        val mapped = mapped(notification(title = "Anna"))

        assertEquals(ProfileKind.PERSONAL, mapped.app.profile.kind)
        assertNotNull(mapped.app.profile.id)
    }

    @Test
    fun `an undescribed profile is private, never a clone`() {
        assertEquals(ProfileKind.PRIVATE, profileKindForUserType(null))
        assertEquals(ProfileKind.WORK, profileKindForUserType(UserManager.USER_TYPE_PROFILE_MANAGED))
        assertEquals(ProfileKind.PRIVATE, profileKindForUserType(UserManager.USER_TYPE_PROFILE_PRIVATE))
        assertEquals(ProfileKind.CLONE, profileKindForUserType(UserManager.USER_TYPE_PROFILE_CLONE))
    }

    @Test
    fun `a locked private profile skips the label lookup`() {
        val locked = NotificationPrivateFacts(
            isPrivateSpaceProfile = true,
            isPrivateSpaceLocked = true,
            isWorkProfilePaused = false,
            isProfileKnown = true,
        )
        val unlocked = locked.copy(isPrivateSpaceLocked = false)

        assertTrue(locked.skipLabelLookup(ProfileKind.PRIVATE, AppIndexStatus.Ready))
        assertTrue(locked.skipLabelLookup(ProfileKind.PRIVATE, AppIndexStatus.Loading))
        assertFalse(unlocked.skipLabelLookup(ProfileKind.PRIVATE, AppIndexStatus.Ready))
        assertFalse(unlocked.skipLabelLookup(ProfileKind.PERSONAL, AppIndexStatus.Ready))
        assertFalse(null.skipLabelLookup(ProfileKind.PERSONAL, AppIndexStatus.Ready))
        assertTrue(
            NotificationPrivateFacts(true, true, false, isProfileKnown = false)
                .skipLabelLookup(ProfileKind.WORK, AppIndexStatus.Ready),
        )
        assertFalse(
            NotificationPrivateFacts(true, true, false, isProfileKnown = false)
                .skipLabelLookup(ProfileKind.WORK, AppIndexStatus.Loading),
        )
    }

    @Test
    fun `an app without a label falls back to a name read from its package`() {
        assertEquals("Chat", mapped(notification(title = "Anna")).app.label)
    }

    @Test
    fun `the ranking facts are the ones the listener read`() {
        val mapped = mapper.map(
            notification = statusBar(notification(title = "Anna")),
            importance = NotificationImportance.LOW,
            matchesInterruptionFilter = false,
        )

        assertEquals(NotificationImportance.LOW, mapped.ranking.importance)
        assertFalse(mapped.ranking.matchesInterruptionFilter)
    }

    @Test
    fun `the content intent arrives with the notification`() {
        val intent = pendingIntent(11)
        val mapped = mapped(notificationWith { it.setContentIntent(intent) })

        assertSame(intent, mapped.contentIntent)
        assertTrue(mapped.actions.isEmpty())
    }

    @Test
    fun `a standard action arrives with its label and intent`() {
        val intent = pendingIntent(12)
        val action = Notification.Action.Builder(0, "Mute", intent).build()
        val mapped = mapped(notificationWith { it.addAction(action) })

        assertEquals(1, mapped.actions.size)
        assertEquals("Mute", mapped.actions.single().label)
        assertSame(intent, mapped.actions.single().intent)
    }

    @Test
    fun `an action that takes a typed reply is captured apart from the standard actions`() {
        val intent = pendingIntent(13)
        val reply = Notification.Action.Builder(0, "Reply", intent)
            .addRemoteInput(
                RemoteInput.Builder(SENTINEL_REPLY_KEY)
                    .setLabel(SENTINEL_REPLY_LABEL)
                    .setChoices(arrayOf<CharSequence>(SENTINEL_CHOICE))
                    .setAllowFreeFormInput(true)
                    .build(),
            )
            .build()
        val mapped = mapped(notificationWith { it.addAction(reply) })

        assertTrue(mapped.actions.isEmpty())
        val captured = mapped.replyAction
        assertNotNull(captured)
        assertEquals("0", captured?.id?.substringBefore(':'))
        assertEquals("Reply", captured?.label)
        assertSame(intent, captured?.intent)
        assertEquals(SENTINEL_REPLY_KEY, captured?.remoteInput?.resultKey)
        assertEquals(SENTINEL_REPLY_LABEL, captured?.remoteInput?.label?.toString())
        assertEquals(listOf(SENTINEL_CHOICE), captured?.remoteInput?.choices?.map { it.toString() })
        assertTrue(captured?.remoteInput?.allowFreeFormInput == true)
    }

    @Test
    fun `an action that only offers choices is a reply without a text field`() {
        val reply = Notification.Action.Builder(0, "Reply", pendingIntent(16))
            .addRemoteInput(
                RemoteInput.Builder(SENTINEL_REPLY_KEY)
                    .setChoices(arrayOf<CharSequence>(SENTINEL_CHOICE))
                    .setAllowFreeFormInput(false)
                    .build(),
            )
            .build()
        val mapped = mapped(notificationWith { it.addAction(reply) })

        assertTrue(mapped.actions.isEmpty())
        assertEquals(listOf(SENTINEL_CHOICE), mapped.replyAction?.choices)
        assertFalse(mapped.replyAction?.remoteInput?.allowFreeFormInput == true)
    }

    @Test
    fun `a standard action and a reply action arrive side by side`() {
        val reply = Notification.Action.Builder(0, SENTINEL_REPLY_ACTION, pendingIntent(17))
            .addRemoteInput(RemoteInput.Builder(SENTINEL_REPLY_KEY).setAllowFreeFormInput(true).build())
            .build()
        val mapped = mapped(
            notificationWith { builder ->
                builder.addAction(Notification.Action.Builder(0, "Mute", pendingIntent(18)).build())
                builder.addAction(reply)
            },
        )

        assertEquals(listOf("Mute"), mapped.actions.map { it.label })
        assertEquals("1", mapped.replyAction?.id?.substringBefore(':'))
    }

    @Test
    fun `the mapped record prints neither its text nor its action labels`() {
        val mapped = mapped(
            notificationWith { builder ->
                builder.setContentTitle(SENTINEL_TITLE)
                builder.setContentText(SENTINEL_BODY)
                builder.setContentIntent(pendingIntent(14))
                builder.addAction(Notification.Action.Builder(0, SENTINEL_ACTION, pendingIntent(15)).build())
                builder.addAction(
                    Notification.Action.Builder(0, SENTINEL_REPLY_ACTION, pendingIntent(19))
                        .addRemoteInput(
                            RemoteInput.Builder(SENTINEL_REPLY_KEY)
                                .setLabel(SENTINEL_REPLY_LABEL)
                                .setChoices(arrayOf<CharSequence>(SENTINEL_CHOICE))
                                .setAllowFreeFormInput(true)
                                .build(),
                        )
                        .build(),
                )
            },
        )

        val sentinels = listOf(
            SENTINEL_TITLE,
            SENTINEL_BODY,
            SENTINEL_ACTION,
            SENTINEL_REPLY_ACTION,
            SENTINEL_REPLY_KEY,
            SENTINEL_REPLY_LABEL,
            SENTINEL_CHOICE,
        )
        val printed = listOf(mapped.toString(), mapped.replyAction.toString())
        sentinels.forEach { sentinel ->
            printed.forEach { text -> assertFalse("$sentinel leaked through $text", text.contains(sentinel)) }
        }
        assertFalse(mapped.actions.single().toString().contains(SENTINEL_ACTION))
    }

    @Test
    fun `an extra stored under the wrong type reads as empty instead of dropping the row`() {
        val mapped = mapped(
            notificationWith { builder ->
                builder.addExtras(
                    Bundle().apply {
                        putInt(Notification.EXTRA_TITLE, 42)
                        putString(Notification.EXTRA_PROGRESS, "not a number")
                    },
                )
            },
        )

        assertEquals("", mapped.content.title)
        assertNull(mapped.content.progress)
    }

    private fun pendingIntent(requestCode: Int): PendingIntent = PendingIntent.getActivity(
        context,
        requestCode,
        Intent(Intent.ACTION_VIEW, Uri.parse("https://example.com/$requestCode")),
        PendingIntent.FLAG_IMMUTABLE,
    )

    private fun mapped(notification: Notification, postTime: Long = 1_000L) =
        mapper.map(statusBar(notification, postTime), NotificationImportance.DEFAULT, matchesInterruptionFilter = true)

    private fun notification(title: String = "", body: String = "") = notificationWith { builder ->
        builder.setContentTitle(title)
        builder.setContentText(body)
        builder.setStyle(Notification.BigTextStyle().bigText(body))
    }

    private fun notificationWith(build: (Notification.Builder) -> Unit): Notification {
        val builder = Notification.Builder(context, CHANNEL)
        build(builder)
        return builder.build()
    }

    private fun message(sender: String, text: String): Bundle = Bundle().apply {
        putCharSequence("sender", sender)
        putCharSequence("text", text)
        putLong("time", 1_000L)
    }

    private fun statusBar(
        notification: Notification,
        postTime: Long = 1_000L,
        user: UserHandle = Process.myUserHandle(),
    ) = StatusBarNotification(
        PACKAGE_NAME,
        PACKAGE_NAME,
        1,
        null,
        10_000,
        10_000,
        0,
        notification,
        user,
        postTime,
    )

    private companion object {
        const val CHANNEL = "messages"
        const val PACKAGE_NAME = "com.example.chat"
        const val SENTINEL_TITLE = "sentinel-title-8a3f"
        const val SENTINEL_BODY = "sentinel-body-5c1d"
        const val SENTINEL_ACTION = "sentinel-action-2b7e"
        const val SENTINEL_REPLY_ACTION = "sentinel-reply-action-9d4a"
        const val SENTINEL_REPLY_KEY = "sentinel-reply-key-7c2e"
        const val SENTINEL_REPLY_LABEL = "sentinel-reply-label-4f8b"
        const val SENTINEL_CHOICE = "sentinel-choice-6a1d"
    }
}
