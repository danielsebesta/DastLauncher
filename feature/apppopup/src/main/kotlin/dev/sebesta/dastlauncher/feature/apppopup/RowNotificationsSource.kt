package dev.sebesta.dastlauncher.feature.apppopup

import kotlinx.coroutines.flow.Flow

interface RowNotificationsSource {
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
