package dev.sebesta.dastlauncher.feature.home.data

import androidx.compose.runtime.Immutable
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.data.notifications.AppNotifications
import dev.sebesta.dastlauncher.data.notifications.NotificationAppKey

/**
 * What each row may show about its notifications, looked up by the app it draws.
 *
 * Notifications belong to a package in a profile, while a row is one activity, so two rows of the same app share one
 * entry. An app with no notifications is absent, and its row draws nothing.
 */
@Immutable
internal class RowNotifications(
    private val byApp: Map<NotificationAppKey, AppNotifications> = emptyMap(),
) {
    fun of(id: AppEntryId): AppNotifications? = byApp[NotificationAppKey(id.packageName, id.profileSerial)]

    companion object {
        val None = RowNotifications()
    }
}
