package dev.sebesta.dastlauncher.data.notifications

import android.app.Notification

internal class NotificationHints(
    val replies: List<CharSequence> = emptyList(),
    val actions: List<Notification.Action> = emptyList(),
    val conversationShortcutId: String? = null,
    val ranked: Boolean = true,
    val channelName: String? = null,
    val showsBadge: Boolean = true,
) {
    override fun toString(): String =
        "NotificationHints(replies=${replies.size}, actions=${actions.size}, " +
            "hasConversationShortcut=${conversationShortcutId != null}, showsBadge=$showsBadge)"
}
