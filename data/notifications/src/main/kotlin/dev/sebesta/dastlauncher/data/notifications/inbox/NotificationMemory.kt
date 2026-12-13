package dev.sebesta.dastlauncher.data.notifications.inbox

internal class NotificationMemory(
    settings: NotificationSettings,
) {
    var settings: NotificationSettings = settings
    var interruptionFilter: InterruptionFilter = InterruptionFilter.ALL

    private val records = linkedMapOf<String, SequencedNotification>()
    private val unavailableProfileIds = mutableSetOf<String>()
    private var nextSequence = 0L

    fun ingest(notification: IncomingNotification, ownPackageName: String) {
        if (notification.isDropped(ownPackageName, unavailableProfileIds)) {
            records.remove(notification.key)
            return
        }
        nextSequence += 1
        records[notification.key] = SequencedNotification(notification, nextSequence)
    }

    fun remove(key: String) {
        records.remove(key)
    }

    fun onOpened(key: String) {
        val current = records[key] ?: return
        if (current.notification.flags.autoCancel) {
            records.remove(key)
        }
    }

    fun setProfileAvailable(profileId: String, available: Boolean) {
        if (available) {
            unavailableProfileIds.remove(profileId)
            return
        }
        unavailableProfileIds.add(profileId)
        val stale = records.filterValues { it.notification.app.profile.id == profileId }.keys.toList()
        stale.forEach(records::remove)
    }

    fun clear() {
        records.clear()
    }

    fun view(): NotificationView = NotificationView(
        records = records.values.toList(),
        settings = settings,
        interruptionFilter = interruptionFilter,
    )
}

internal data class SequencedNotification(
    val notification: IncomingNotification,
    val sequence: Long,
)

internal data class NotificationView(
    val records: List<SequencedNotification>,
    val settings: NotificationSettings,
    val interruptionFilter: InterruptionFilter,
)
