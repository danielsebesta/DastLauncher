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
}
