package dev.sebesta.dastlauncher.data.notifications.inbox

import dev.sebesta.dastlauncher.core.model.NotificationPicture
import dev.sebesta.dastlauncher.data.notifications.model.ProgressReport
import dev.sebesta.dastlauncher.data.notifications.model.SheetChronometer

internal data class NotificationContent(
    val title: String = "",
    val body: String = "",
    val bigText: String = "",
    val messages: List<ConversationLine> = emptyList(),
    val progress: ProgressReport? = null,
    val systemRedacted: Boolean = false,
    val publicTitle: String = "",
    val publicBody: String = "",
    val conversationTitle: String = "",
    val groupConversation: Boolean = false,
    val lines: List<InboxLine> = emptyList(),
    val email: Boolean = false,
    val largeIcon: NotificationPicture? = null,
    val image: NotificationPicture? = null,
    val writtenAtMillis: Long? = null,
    val account: String = "",
    val status: String = "",
    val chronometer: SheetChronometer? = null,
    val imageDescription: String = "",
    val repliesSent: List<String> = emptyList(),
    val conversationIcon: NotificationPicture? = null,
    val callerIcon: NotificationPicture? = null,
    val hasOwnLayout: Boolean = false,
) {
    override fun toString(): String =
        "NotificationContent(hasTitle=${title.isNotEmpty()}, hasBody=${body.isNotEmpty()}, " +
            "hasBigText=${bigText.isNotEmpty()}, messages=${messages.size}, systemRedacted=$systemRedacted, " +
            "hasPublicTitle=${publicTitle.isNotEmpty()}, hasPublicBody=${publicBody.isNotEmpty()}, " +
            "group=$groupConversation, lines=${lines.size}, email=$email, hasLargeIcon=${largeIcon != null}, " +
            "hasImage=${image != null}, hasAccount=${account.isNotEmpty()}, " +
            "hasStatus=${status.isNotEmpty()}, chronometer=$chronometer, repliesSent=${repliesSent.size}, " +
            "hasOwnLayout=$hasOwnLayout)"
}
