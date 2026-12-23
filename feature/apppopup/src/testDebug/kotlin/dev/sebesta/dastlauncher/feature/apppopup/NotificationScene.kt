package dev.sebesta.dastlauncher.feature.apppopup

import dev.sebesta.dastlauncher.core.model.MessageAttachment
import dev.sebesta.dastlauncher.core.model.NotificationActionKind
import dev.sebesta.dastlauncher.core.model.NotificationPicture
import dev.sebesta.dastlauncher.core.model.NotificationPictureKind

internal enum class NotificationScene(val notifications: List<RowNotification>) {
    Chats(
        listOf(
            RowNotification(
                key = "alice",
                title = "Alice Nováková",
                body = "",
                postedAtMillis = NOW - 2 * MINUTE,
                conversation = RowConversation(
                    group = false,
                    messages = listOf(
                        RowMessage("Alice Nováková", "Jdeš večer?", NOW - 9 * MINUTE),
                        RowMessage("", "Jasně, kdy?", NOW - 5 * MINUTE, own = true),
                        RowMessage("Alice Nováková", "V sedm u kina, lístky mám. Vezmi bundu.", NOW - 2 * MINUTE),
                    ),
                ),
                avatar = picture("alice", NotificationPictureKind.Sender, 0),
                actions = listOf(
                    RowNotificationAction("like", "To se mi líbí", NotificationActionKind.ThumbsUp),
                    RowNotificationAction("mute", "Ztlumit", NotificationActionKind.Mute),
                ),
                reply = RowNotificationReply("reply", "Odpovědět", choices = listOf("👍", "❤️", "Jsem na cestě")),
            ),
            RowNotification(
                key = "family",
                title = "Rodina",
                body = "",
                postedAtMillis = NOW - 64 * MINUTE,
                conversation = RowConversation(
                    group = true,
                    messages = listOf(
                        RowMessage("Petr", "Kdo koupí chleba?", NOW - 70 * MINUTE),
                        RowMessage("Mamka", "Já", NOW - 65 * MINUTE),
                        RowMessage("Mamka", "A mléko taky", NOW - 64 * MINUTE),
                    ),
                ),
                actions = listOf(
                    RowNotificationAction("read", "Označit jako přečtené", NotificationActionKind.MarkAsRead),
                ),
                reply = RowNotificationReply("reply", "Odpovědět"),
            ),
        ),
    ),
    Mail(
        listOf(
            RowNotification(
                key = "mail",
                title = "Jana Nováková",
                body = "Ahoj, posílám tabulku a dvě fotky z místa. Podívej se na druhý list, prosím.",
                postedAtMillis = NOW - 12 * MINUTE,
                subject = "Podklady na pondělí",
                account = "me@example.com",
                avatar = picture("mail", NotificationPictureKind.LargeIcon, 1),
                actions = listOf(
                    RowNotificationAction("a", "Archivovat", NotificationActionKind.Archive),
                    RowNotificationAction("d", "Smazat", NotificationActionKind.Delete),
                ),
                reply = RowNotificationReply("reply", "Odpovědět"),
            ),
            RowNotification(
                key = "inbox",
                title = "2 nové zprávy",
                body = "",
                postedAtMillis = NOW - 26 * 60 * MINUTE,
                lines = listOf(
                    RowNotificationLine("GitHub", "Release 0.1.6 is out"),
                    RowNotificationLine("Banka", "Výpis za prosinec"),
                ),
            ),
        ),
    ),
    Social(
        listOf(
            RowNotification(
                key = "activity",
                title = "Instagram",
                body = "alice a 99 dalších: To se mi líbí",
                account = "dast.official",
                postedAtMillis = NOW - 3 * MINUTE,
                avatar = picture("activity", NotificationPictureKind.LargeIcon, 2),
                image = picture("activity", NotificationPictureKind.Image, 1),
            ),
            RowNotification(
                key = "backup",
                title = "Záloha",
                body = "Zálohuji fotky",
                postedAtMillis = NOW - 3 * MINUTE,
                clearable = false,
                progress = RowProgress(fraction = 0.4f),
            ),
        ),
    ),
    Live(
        listOf(
            RowNotification(
                key = "call",
                title = "Alice Nováková",
                body = "Příchozí hovor",
                postedAtMillis = NOW,
                clearable = false,
                avatar = picture("alice", NotificationPictureKind.Caller, 0),
                actions = listOf(
                    RowNotificationAction("answer", "", NotificationActionKind.AnswerCall),
                    RowNotificationAction("decline", "", NotificationActionKind.DeclineCall),
                ),
            ),
            RowNotification(
                key = "courier",
                title = "Kurýr je na cestě",
                body = "Zbývají 2 zastávky",
                postedAtMillis = NOW,
                clearable = false,
                status = "5 min",
                progress = RowProgress(
                    fraction = 0.55f,
                    segments = listOf(0.3f, 0.4f, 0.3f),
                    points = listOf(0.3f, 0.7f),
                ),
            ),
            RowNotification(
                key = "timer",
                title = "Těstoviny",
                body = "Časovač",
                postedAtMillis = NOW,
                chronometer = RowChronometer(baseMillis = NOW + 8 * MINUTE, countsDown = true),
            ),
            RowNotification(
                key = "voice",
                title = "Petr",
                body = "",
                postedAtMillis = NOW - MINUTE,
                conversation = RowConversation(
                    group = false,
                    messages = listOf(
                        RowMessage("Petr", "", NOW - 2 * MINUTE, attachment = MessageAttachment.Image),
                        RowMessage("Petr", "", NOW - MINUTE, attachment = MessageAttachment.Audio),
                    ),
                ),
                image = picture("voice", NotificationPictureKind.Image, 2),
            ),
        ),
    ),
}

private const val MINUTE = 60_000L

private fun picture(key: String, kind: NotificationPictureKind, identity: Long) = NotificationPicture(
    key,
    kind,
    identity,
)
