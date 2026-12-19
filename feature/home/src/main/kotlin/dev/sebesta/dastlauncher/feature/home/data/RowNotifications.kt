package dev.sebesta.dastlauncher.feature.home.data

import androidx.compose.runtime.Immutable
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.data.notifications.AppNotifications
import dev.sebesta.dastlauncher.data.notifications.NotificationAppKey

@Immutable
internal class RowNotifications(
    private val byApp: Map<NotificationAppKey, AppNotifications> = emptyMap(),
) {
    fun of(id: AppEntryId): AppNotifications? = byApp[NotificationAppKey(id.packageName, id.profileSerial)]

    companion object {
        val None = RowNotifications()
    }
}
