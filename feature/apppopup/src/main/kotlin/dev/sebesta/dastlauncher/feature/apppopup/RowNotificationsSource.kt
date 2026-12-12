package dev.sebesta.dastlauncher.feature.apppopup

import kotlinx.coroutines.flow.Flow

/**
 * Where the row popup gets an app's notifications, and where its notification buttons go.
 *
 * The notification listener implements it and binds it in Hilt; until then [None] is used and the popup shows no
 * notification block. The popup collects [notifications] only while it is open for that app.
 */
interface RowNotificationsSource {
    /** The cards for one app in one profile, newest first. An empty list means there is nothing to show. */
    fun notifications(packageName: String, profileSerial: Long): Flow<List<RowNotification>>

    /** Fires the card's own intent. */
    fun open(key: String) = Unit

    fun dismiss(key: String) = Unit

    fun dismissAll(keys: List<String>) = Unit

    fun perform(key: String, actionId: String) = Unit

    companion object {
        /** The default while no notification listener is wired in. */
        val None: RowNotificationsSource = NoRowNotifications
    }
}
