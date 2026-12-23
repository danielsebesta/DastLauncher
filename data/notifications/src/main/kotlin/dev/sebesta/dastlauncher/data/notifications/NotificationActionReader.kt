package dev.sebesta.dastlauncher.data.notifications

import android.app.Notification
import android.app.PendingIntent
import android.app.RemoteInput
import android.os.Build
import dev.sebesta.dastlauncher.core.model.NotificationActionKind
import dev.sebesta.dastlauncher.data.notifications.inbox.IncomingAction
import dev.sebesta.dastlauncher.data.notifications.inbox.IncomingReplyAction

internal object NotificationActionReader {
    fun actions(notification: Notification): List<IncomingAction> =
        notification.actions.orEmpty().mapIndexedNotNull { index, action ->
            val label = action.title?.toString().orEmpty()
            val intent = action.actionIntent
            if (label.isBlank() || intent == null || !action.remoteInputs.isNullOrEmpty()) {
                null
            } else {
                IncomingAction(
                    id = stableId(index, label),
                    label = label,
                    intent = intent,
                    kind = kindOf(action.semanticAction),
                    opensApp = intent.opensActivity(),
                )
            }
        }.sortedBy { it.kind.ordinal }

    fun reply(notification: Notification, suggestions: List<CharSequence>): IncomingReplyAction? {
        val replies = notification.actions.orEmpty().mapIndexedNotNull { index, action ->
            val intent = action.actionIntent ?: return@mapIndexedNotNull null
            val input = action.remoteInputs?.firstOrNull { it.accepts() } ?: return@mapIndexedNotNull null
            IncomingReplyAction(
                id = stableId(index, action.title?.toString().orEmpty()),
                label = action.title?.toString().orEmpty(),
                intent = intent,
                remoteInput = input,
                choices = choicesOf(input, suggestions),
            )
        }
        return replies.firstOrNull { it.remoteInput.allowFreeFormInput } ?: replies.firstOrNull()
    }

    private fun stableId(index: Int, label: String): String = "$index:${label.hashCode()}"

    private fun RemoteInput.accepts(): Boolean = allowFreeFormInput || !choices.isNullOrEmpty()

    private fun choicesOf(input: RemoteInput, suggestions: List<CharSequence>): List<String> {
        val offered = input.choices.orEmpty().toList().ifEmpty {
            suggestions.takeIf { input.allowFreeFormInput }.orEmpty()
        }
        return offered.map { it.toString().trim() }.filter { it.isNotEmpty() }.distinct()
    }

    private fun PendingIntent.opensActivity(): Boolean =
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && runCatching { isActivity }.getOrDefault(false)

    private fun kindOf(semanticAction: Int): NotificationActionKind = when (semanticAction) {
        Notification.Action.SEMANTIC_ACTION_THUMBS_UP -> NotificationActionKind.ThumbsUp
        Notification.Action.SEMANTIC_ACTION_THUMBS_DOWN -> NotificationActionKind.ThumbsDown
        Notification.Action.SEMANTIC_ACTION_MARK_AS_READ -> NotificationActionKind.MarkAsRead
        Notification.Action.SEMANTIC_ACTION_MARK_AS_UNREAD -> NotificationActionKind.MarkAsUnread
        Notification.Action.SEMANTIC_ACTION_ARCHIVE -> NotificationActionKind.Archive
        Notification.Action.SEMANTIC_ACTION_DELETE -> NotificationActionKind.Delete
        Notification.Action.SEMANTIC_ACTION_MUTE -> NotificationActionKind.Mute
        else -> NotificationActionKind.Other
    }
}
