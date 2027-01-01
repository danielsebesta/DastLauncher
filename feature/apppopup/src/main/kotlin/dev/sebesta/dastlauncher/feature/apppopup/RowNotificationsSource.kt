package dev.sebesta.dastlauncher.feature.apppopup

import dev.sebesta.dastlauncher.core.model.NoticeRuleChange
import dev.sebesta.dastlauncher.core.model.NoticeSnooze
import kotlinx.coroutines.flow.Flow

interface RowNotificationsSource {
    fun snooze(key: String, duration: NoticeSnooze)

    fun changeRule(change: NoticeRuleChange)

    fun notifications(packageName: String, profileSerial: Long): Flow<List<RowNotification>>

    fun open(key: String): Boolean

    fun dismiss(key: String)

    fun dismissAll(keys: List<String>)

    fun perform(key: String, actionId: String): Boolean

    fun reply(key: String, actionId: String, text: String): Boolean
}
