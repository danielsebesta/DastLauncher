package dev.sebesta.dastlauncher.data.notifications

import dev.sebesta.dastlauncher.data.notifications.model.AppSheet
import kotlinx.coroutines.flow.Flow

/**
 * The notifications of every app, read from the system and kept in memory only (spec §2.8). Revoking access empties
 * both flows.
 *
 * An app with nothing to show is absent from the maps, so a row draws no indicator and the Row popup draws its empty
 * state.
 */
interface RowNotificationsSource {
    /** The eligible count and the newest preview of each app that has notifications right now. */
    val rows: Flow<Map<NotificationAppKey, AppNotifications>>

    /** Every stored notification of each app, split into normal and silent, for that app's Row popup. */
    val sheets: Flow<Map<NotificationAppKey, AppSheet>>

    /**
     * Fires the stored notification's own intent. True when it fired; false when there is nothing to fire, so a
     * preview tap can fall back to launching the app (spec §2.3 rule 17).
     */
    fun open(key: String): Boolean = false

    /**
     * Cancels one clearable notification in the system and drops it from memory at once. A notification that
     * cannot be cleared stays.
     */
    fun dismiss(key: String) = Unit

    /** Cancels every given clearable notification of one app and drops them from memory (spec §2.5 rule 24). */
    fun dismissAll(keys: List<String>) = Unit

    /** Runs one of a notification's own action buttons by its id. True when its intent fired. */
    fun perform(key: String, actionId: String): Boolean = false

    /**
     * Sends [text] as the typed reply of the action [actionId] on the notification [key]. True when the reply
     * intent fired; an auto-cancel notification is then dropped at once, as on open. False keeps the
     * notification and the caller keeps the text for a retry. The text is never stored or printed.
     */
    fun reply(key: String, actionId: String, text: String): Boolean = false
}
