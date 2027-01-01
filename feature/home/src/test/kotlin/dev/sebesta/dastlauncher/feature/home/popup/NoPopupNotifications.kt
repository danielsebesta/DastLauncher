package dev.sebesta.dastlauncher.feature.home.popup

import dev.sebesta.dastlauncher.core.model.NoticeRuleChange
import dev.sebesta.dastlauncher.core.model.NoticeSnooze
import dev.sebesta.dastlauncher.feature.apppopup.RowNotification
import dev.sebesta.dastlauncher.feature.apppopup.RowNotificationsSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

internal object NoPopupNotifications : RowNotificationsSource {
    override fun notifications(packageName: String, profileSerial: Long): Flow<List<RowNotification>> =
        flowOf(emptyList())

    override fun open(key: String): Boolean = false

    override fun dismiss(key: String) = Unit

    override fun dismissAll(keys: List<String>) = Unit

    override fun perform(key: String, actionId: String): Boolean = false

    override fun reply(key: String, actionId: String, text: String): Boolean = false

    override fun snooze(key: String, duration: NoticeSnooze) = Unit

    override fun changeRule(change: NoticeRuleChange) = Unit
}
