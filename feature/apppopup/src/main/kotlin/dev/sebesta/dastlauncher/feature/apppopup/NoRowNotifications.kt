package dev.sebesta.dastlauncher.feature.apppopup

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

internal object NoRowNotifications : RowNotificationsSource {
    override fun notifications(packageName: String, profileSerial: Long): Flow<List<RowNotification>> =
        flowOf(emptyList())
}
