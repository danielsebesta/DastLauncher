package dev.sebesta.dastlauncher.data.notifications

import android.app.Notification
import android.app.RemoteInput
import dev.sebesta.dastlauncher.core.model.NotificationActionKind
import dev.sebesta.dastlauncher.data.notifications.inbox.IncomingAction
import dev.sebesta.dastlauncher.data.notifications.inbox.IncomingReplyAction

internal object NotificationActionReader {
    fun actions(notification: Notification, suggested: List<Notification.Action> = emptyList()): List<IncomingAction> {
        val calls = NotificationCallReader.actions(notification.extras)
        val callIntents = calls.map { it.intent }.toSet()
        val own = notification.actions.orEmpty()
            .mapIndexedNotNull { index, action -> plainAction("$index", action) }
            .filterNot { it.intent in callIntents }
        val labels = own.map { it.label }.toSet()
        val extra = suggested
            .mapIndexedNotNull { index, action -> plainAction("$SUGGESTED_PREFIX$index", action) }
            .map { it.copy(kind = NotificationActionKind.Other) }
            .filterNot { it.label in labels }
            .take(MAX_SUGGESTED)
        return (calls + own).sortedBy { it.kind.ordinal } + extra
    }

    private fun plainAction(position: String, action: Notification.Action): IncomingAction? {
        val label = action.title?.toString().orEmpty()
        val intent = action.actionIntent
        if (label.isBlank() || intent == null || !action.remoteInputs.isNullOrEmpty()) return null
        return IncomingAction(
            id = stableId(position, label),
            label = label,
            intent = intent,
            kind = kindOf(action.semanticAction),
            opensApp = intent.opensActivity(),
        )
    }

    fun reply(notification: Notification, suggestions: List<CharSequence>): IncomingReplyAction? {
        val replies = notification.actions.orEmpty().mapIndexedNotNull { index, action ->
            val intent = action.actionIntent ?: return@mapIndexedNotNull null
            val input = action.remoteInputs?.firstOrNull { it.accepts() } ?: return@mapIndexedNotNull null
            IncomingReplyAction(
                id = stableId("$index", action.title?.toString().orEmpty()),
                label = action.title?.toString().orEmpty(),
                intent = intent,
                remoteInput = input,
                choices = choicesOf(input, suggestions),
            )
        }
        return replies.firstOrNull { it.remoteInput.allowFreeFormInput } ?: replies.firstOrNull()
    }

    private fun stableId(position: String, label: String): String = "$position:${label.hashCode()}"

    private fun RemoteInput.accepts(): Boolean = allowFreeFormInput || !choices.isNullOrEmpty()

    private fun choicesOf(input: RemoteInput, suggestions: List<CharSequence>): List<String> {
        val offered = input.choices.orEmpty().toList().ifEmpty {
            suggestions.takeIf { input.allowFreeFormInput }.orEmpty()
        }
        return offered.map { it.toString().trim() }.filter { it.isNotEmpty() }.distinct()
    }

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

    private const val SUGGESTED_PREFIX = "suggested-"
    private const val MAX_SUGGESTED = 2
}
