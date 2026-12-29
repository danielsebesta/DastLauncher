package dev.sebesta.dastlauncher.feature.apppopup

import dev.sebesta.dastlauncher.core.model.NoticeRuleChange
import dev.sebesta.dastlauncher.core.model.NoticeSnooze
import kotlinx.coroutines.flow.Flow

interface RowNotificationsSource {
    fun snooze(key: String, duration: NoticeSnooze) = Unit

    fun changeRule(change: NoticeRuleChange) = Unit

    fun notifications(packageName: String, profileSerial: Long): Flow<List<RowNotification>>

    fun open(key: String): Boolean = false

    fun dismiss(key: String) = Unit

    fun dismissAll(keys: List<String>) = Unit

    fun perform(key: String, actionId: String): Boolean = false

    fun reply(key: String, actionId: String, text: String): Boolean = false

    companion object {
        val None: RowNotificationsSource = NoRowNotifications
    }
}
