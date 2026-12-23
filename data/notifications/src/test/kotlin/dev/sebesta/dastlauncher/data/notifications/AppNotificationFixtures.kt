package dev.sebesta.dastlauncher.data.notifications

import android.app.Notification
import android.app.PendingIntent
import android.app.Person
import android.app.RemoteInput
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.Icon
import android.os.Process
import android.service.notification.StatusBarNotification
import android.text.SpannableString
import android.text.style.StyleSpan
import androidx.core.graphics.createBitmap
import androidx.core.net.toUri

internal class AppNotificationFixtures(private val context: Context) {
    private var requestCode = 0

    fun gmailMessage(
        id: Int = 1,
        sender: String = "Jana Nováková",
        subject: String = "Podklady na pondělí",
    ) = posted(GMAIL, id) {
        setCategory(Notification.CATEGORY_EMAIL)
        setContentTitle(sender)
        setContentText(subject)
        setSubText("me@example.com")
        setLargeIcon(Icon.createWithBitmap(square(Color.GREEN)))
        setStyle(Notification.BigTextStyle().bigText("$subject\nAhoj, posílám tabulku a dvě fotky."))
        setGroup(GMAIL_GROUP)
        addAction(action("Archivovat", Notification.Action.SEMANTIC_ACTION_ARCHIVE))
        addAction(action("Smazat", Notification.Action.SEMANTIC_ACTION_DELETE))
        addAction(replyAction("Odpovědět"))
    }

    fun gmailSummary() = posted(GMAIL, id = 0) {
        setCategory(Notification.CATEGORY_EMAIL)
        setContentTitle("2 nové zprávy")
        setStyle(
            Notification.InboxStyle()
                .addLine(inboxLine("Jana Nováková", "Podklady na pondělí"))
                .addLine(inboxLine("GitHub", "Release 0.1.6 is out")),
        )
        setGroup(GMAIL_GROUP)
        setGroupSummary(true)
    }

    fun messengerChat(posted: Long = 1_011L) = posted(MESSENGER, id = 11, postTime = posted) {
        setShortcutId("alice")
        setStyle(
            Notification.MessagingStyle(ME)
                .addMessage("Jdeš večer?", 1_000L, ALICE)
                .addMessage("Jasně", 2_000L, null as Person?)
                .addMessage("Tak v sedm u kina", 3_000L, ALICE),
        )
        addAction(action("To se mi líbí", Notification.Action.SEMANTIC_ACTION_THUMBS_UP))
        addAction(action("Ztlumit", Notification.Action.SEMANTIC_ACTION_MUTE))
        addAction(replyAction("Odpovědět", "👍", "❤️", "Jsem na cestě"))
    }

    fun messengerChatAfterReply() = posted(MESSENGER, id = 11, postTime = 5_000L) {
        setStyle(
            Notification.MessagingStyle(ME)
                .addMessage("Tak v sedm u kina", 3_000L, ALICE)
                .addMessage("Budu tam", 4_000L, ME),
        )
    }

    fun whatsAppGroup() = posted(WHATSAPP, id = 21) {
        setStyle(
            Notification.MessagingStyle(ME)
                .setConversationTitle("Rodina")
                .setGroupConversation(true)
                .addMessage("Kdo koupí chleba?", 1_000L, ALICE)
                .addMessage("Já", 2_000L, BOB)
                .addMessage("Díky", 3_000L, ALICE)
                .addMessage("A mléko", 4_000L, BOB),
        )
        setGroup(WHATSAPP_GROUP)
        addAction(replyAction("Odpovědět"))
        addAction(action("Označit jako přečtené", Notification.Action.SEMANTIC_ACTION_MARK_AS_READ))
    }

    fun whatsAppSummary() = posted(WHATSAPP, id = 20) {
        setContentTitle("WhatsApp")
        setContentText("4 zprávy z 1 chatu")
        setStyle(Notification.InboxStyle().addLine("Bob @ Rodina: A mléko"))
        setGroup(WHATSAPP_GROUP)
        setGroupSummary(true)
    }

    fun instagramDirect() = posted(INSTAGRAM, id = 31, postTime = 3_000L) {
        setSubText("dast.official")
        setStyle(Notification.MessagingStyle(ME).addMessage("Viděl jsi to?", 3_000L, ALICE))
        addAction(replyAction("Odpovědět"))
    }

    fun instagramActivity() = posted(INSTAGRAM, id = 32, postTime = 2_000L) {
        setContentTitle("Instagram")
        setSubText("dast.foto")
        setContentText("alice a 99 dalších: To se mi líbí")
        setLargeIcon(Icon.createWithBitmap(square(Color.MAGENTA)))
        setStyle(Notification.BigPictureStyle().bigPicture(square(Color.BLUE, WIDE_SIDE)))
    }

    fun discordChannel() = posted(DISCORD, id = 41) {
        setStyle(
            Notification.MessagingStyle(ME)
                .setConversationTitle("#obecné (Dast)")
                .setGroupConversation(true)
                .addMessage("Build prošel", 1_000L, BOB)
                .addMessage("Super", 2_000L, ALICE),
        )
        addAction(replyAction("Odpovědět"))
    }

    fun posted(
        packageName: String,
        id: Int,
        postTime: Long = 1_000L + id,
        build: Notification.Builder.() -> Unit,
    ): StatusBarNotification = StatusBarNotification(
        packageName,
        packageName,
        id,
        null,
        APP_UID,
        APP_UID,
        0,
        Notification.Builder(context, "channel").apply(build).build(),
        Process.myUserHandle(),
        postTime,
    )

    fun action(label: String, semantic: Int): Notification.Action =
        Notification.Action.Builder(null, label, pendingIntent()).setSemanticAction(semantic).build()

    fun replyAction(label: String, vararg choices: String): Notification.Action =
        Notification.Action.Builder(null, label, pendingIntent())
            .setSemanticAction(Notification.Action.SEMANTIC_ACTION_REPLY)
            .addRemoteInput(
                RemoteInput.Builder("reply")
                    .setLabel(label)
                    .setChoices(choices.takeIf { it.isNotEmpty() }?.map { it as CharSequence }?.toTypedArray())
                    .build(),
            )
            .build()

    fun pendingIntent(): PendingIntent {
        requestCode += 1
        return PendingIntent.getBroadcast(context, requestCode, Intent("fixture.$requestCode"), FLAGS)
    }

    private fun inboxLine(sender: String, subject: String) = SpannableString("$sender $subject").apply {
        setSpan(StyleSpan(Typeface.BOLD), 0, sender.length, 0)
    }

    companion object {
        const val GMAIL = "com.google.android.gm"
        const val MESSENGER = "com.facebook.orca"
        const val WHATSAPP = "com.whatsapp"
        const val INSTAGRAM = "com.instagram.android"
        const val DISCORD = "com.discord"
        private const val GMAIL_GROUP = "gmail-account"
        private const val WHATSAPP_GROUP = "group_key_messages"
        private const val APP_UID = 10_100
        private const val WIDE_SIDE = 640
        private const val FLAGS = PendingIntent.FLAG_MUTABLE
        private const val AVATAR_SIDE = 96

        val ME: Person = Person.Builder().setName("Me").setKey("me").build()
        val ALICE: Person = person("Alice", Icon.createWithBitmap(square(Color.RED)))
        val BOB: Person = person("Bob", Icon.createWithContentUri("content://com.whatsapp.avatars/bob".toUri()))

        fun person(name: String, icon: Icon?): Person =
            Person.Builder().setName(name).setKey(name.lowercase()).setIcon(icon).build()

        fun square(color: Int, width: Int = AVATAR_SIDE, height: Int = AVATAR_SIDE): Bitmap =
            createBitmap(width, height).apply { eraseColor(color) }
    }
}
