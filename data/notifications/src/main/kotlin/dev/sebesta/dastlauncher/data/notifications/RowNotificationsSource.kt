package dev.sebesta.dastlauncher.data.notifications

import dev.sebesta.dastlauncher.data.notifications.model.AppSheet
import kotlinx.coroutines.flow.Flow

interface RowNotificationsSource {
    val rows: Flow<Map<NotificationAppKey, AppNotifications>>

    val sheets: Flow<Map<NotificationAppKey, AppSheet>>

    fun open(key: String): Boolean = false

    fun dismiss(key: String) = Unit

    fun dismissAll(keys: List<String>) = Unit

    fun perform(key: String, actionId: String): Boolean = false

    fun reply(key: String, actionId: String, text: String): Boolean = false
}
