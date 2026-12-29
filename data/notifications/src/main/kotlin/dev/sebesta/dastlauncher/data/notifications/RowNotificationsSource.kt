package dev.sebesta.dastlauncher.data.notifications

import dev.sebesta.dastlauncher.core.model.NoticeRuleChange
import dev.sebesta.dastlauncher.core.model.NoticeSnooze
import dev.sebesta.dastlauncher.data.notifications.model.AppSheet
import kotlinx.coroutines.flow.Flow

interface RowNotificationsSource {
    fun snooze(key: String, duration: NoticeSnooze) = Unit

    fun changeRule(change: NoticeRuleChange) = Unit
    fun clearCollected(keys: Set<String>) = Unit

    val rows: Flow<Map<NotificationAppKey, AppNotifications>>

    val sheets: Flow<Map<NotificationAppKey, AppSheet>>

    val summarySheets: Flow<Map<NotificationAppKey, AppSheet>> get() = sheets

    fun markSummaryRead(key: String) = Unit

    fun open(key: String): Boolean = false

    fun dismiss(key: String) = Unit

    fun dismissAll(keys: List<String>) = Unit

    fun perform(key: String, actionId: String): Boolean = false

    fun reply(key: String, actionId: String, text: String): Boolean = false
}
